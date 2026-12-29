import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isShop, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { formatDate, parseDecimal, parseVnd, uiDateToIso } from "../format";
import { label, t } from "../i18n";
import { CATEGORIES, LOCATIONS, UNITS, type Item } from "../types";

export function ItemEditPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const shop = isShop(useAuth().user);
  const [item, setItem] = useState<Item | null>(null);
  const [name, setName] = useState("");
  const [category, setCategory] = useState<(typeof CATEGORIES)[number]>("THUC_PHAM");
  const [location, setLocation] = useState<(typeof LOCATIONS)[number]>("TU_LANH");
  const [unit, setUnit] = useState<(typeof UNITS)[number]>("HOP");
  const [threshold, setThreshold] = useState("");
  const [expiry, setExpiry] = useState("");
  const [costPrice, setCostPrice] = useState("");
  const [sellPrice, setSellPrice] = useState("");
  const [note, setNote] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!id) {
      return;
    }
    api<Item>(`/items/${id}`)
      .then((body) => {
        setItem(body);
        setName(body.name);
        setCategory(body.category as (typeof CATEGORIES)[number]);
        setLocation(body.location as (typeof LOCATIONS)[number]);
        setUnit(body.unit as (typeof UNITS)[number]);
        setThreshold(String(body.reorderThreshold));
        setExpiry(body.expiryDate ? formatDate(body.expiryDate) : "");
        setCostPrice(String(body.costPrice ?? 0));
        setSellPrice(String(body.sellPrice ?? 0));
        setNote(body.note ?? "");
      })
      .catch((err: unknown) => setError(errorMessage(err)));
  }, [id]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!id || !item) {
      return;
    }
    const reorder = parseDecimal(threshold);
    if (reorder === null) {
      setError(t("itemForm.thresholdRequired"));
      return;
    }
    if (Number.isNaN(reorder)) {
      setError(t("itemForm.thresholdInvalid"));
      return;
    }
    const expiryDate = uiDateToIso(expiry);
    if (expiryDate === "") {
      setError(t("itemForm.expiryInvalid"));
      return;
    }
    let prices: { costPrice?: number; sellPrice?: number } = {};
    if (shop) {
      const cost = parseVnd(costPrice);
      const sell = parseVnd(sellPrice);
      if (cost === null || sell === null) {
        setError(t("itemForm.priceInvalid"));
        return;
      }
      prices = { costPrice: cost, sellPrice: sell };
    }
    setSaving(true);
    setError(null);
    try {
      await api(`/items/${id}`, {
        method: "PUT",
        body: JSON.stringify({
          name,
          category,
          location,
          unit,
          quantity: item.quantity,
          reorderThreshold: reorder,
          expiryDate,
          note: note.trim() ? note.trim() : null,
          ...prices,
        }),
      });
      navigate("/items");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  if (!item && !error) {
    return <p className="muted">{t("common.loading")}</p>;
  }

  return (
    <>
      <h1>{t("itemForm.editTitle")}</h1>
      {error ? <Alert kind="error" text={error} /> : null}
      {item ? (
        <form className="panel form-grid" onSubmit={(event) => void onSubmit(event)}>
          <div className="full">
            <label htmlFor="name">{t("itemForm.name")}</label>
            <input id="name" maxLength={80} required value={name} onChange={(event) => setName(event.target.value)} />
          </div>
          <div>
            <label htmlFor="category">{t("itemForm.category")}</label>
            <select id="category" value={category} onChange={(event) => setCategory(event.target.value as typeof category)}>
              {CATEGORIES.map((code) => (
                <option key={code} value={code}>
                  {label("category", code)}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="location">{t("itemForm.location")}</label>
            <select id="location" value={location} onChange={(event) => setLocation(event.target.value as typeof location)}>
              {LOCATIONS.map((code) => (
                <option key={code} value={code}>
                  {label("location", code)}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="unit">{t("itemForm.unit")}</label>
            <select id="unit" value={unit} onChange={(event) => setUnit(event.target.value as typeof unit)}>
              {UNITS.map((code) => (
                <option key={code} value={code}>
                  {label("unit", code)}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="threshold">{t("itemForm.threshold")}</label>
            <input
              id="threshold"
              inputMode="decimal"
              required
              value={threshold}
              onChange={(event) => setThreshold(event.target.value)}
            />
          </div>
          <div>
            <label htmlFor="expiry">{t("itemForm.expiry")}</label>
            <input
              id="expiry"
              placeholder={t("itemForm.expiryPlaceholder")}
              value={expiry}
              onChange={(event) => setExpiry(event.target.value)}
            />
          </div>
          {shop ? (
            <>
              <div>
                <label htmlFor="costPrice">{t("itemForm.costPrice")}</label>
                <input
                  id="costPrice"
                  inputMode="numeric"
                  placeholder={t("itemForm.pricePlaceholder")}
                  value={costPrice}
                  onChange={(event) => setCostPrice(event.target.value)}
                />
              </div>
              <div>
                <label htmlFor="sellPrice">{t("itemForm.sellPrice")}</label>
                <input
                  id="sellPrice"
                  inputMode="numeric"
                  placeholder={t("itemForm.pricePlaceholder")}
                  value={sellPrice}
                  onChange={(event) => setSellPrice(event.target.value)}
                />
              </div>
            </>
          ) : null}
          <div className="full">
            <label htmlFor="note">{t("itemForm.note")}</label>
            <textarea id="note" rows={3} maxLength={200} value={note} onChange={(event) => setNote(event.target.value)} />
          </div>
          <div className="full form-actions">
            <button className="btn btn-primary" type="submit" disabled={saving}>
              {saving ? t("common.saving") : t("itemForm.save")}
            </button>
            <Link className="btn btn-ghost btn-small" to="/items">
              {t("common.cancel")}
            </Link>
          </div>
        </form>
      ) : null}
    </>
  );
}
