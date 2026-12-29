import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isShop, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { parseDecimal, parseVnd, uiDateToIso } from "../format";
import { label, t } from "../i18n";
import { CATEGORIES, LOCATIONS, UNITS } from "../types";

export function ItemNewPage() {
  const navigate = useNavigate();
  const shop = isShop(useAuth().user);
  const [name, setName] = useState("");
  const [category, setCategory] = useState<(typeof CATEGORIES)[number]>("THUC_PHAM");
  const [location, setLocation] = useState<(typeof LOCATIONS)[number]>("TU_LANH");
  const [unit, setUnit] = useState<(typeof UNITS)[number]>("HOP");
  const [quantity, setQuantity] = useState("");
  const [threshold, setThreshold] = useState("");
  const [expiry, setExpiry] = useState("");
  const [costPrice, setCostPrice] = useState("");
  const [sellPrice, setSellPrice] = useState("");
  const [note, setNote] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    const qty = parseDecimal(quantity);
    const reorder = parseDecimal(threshold);
    if (qty === null) {
      setError(t("itemForm.qtyRequired"));
      return;
    }
    if (Number.isNaN(qty)) {
      setError(t("itemForm.qtyInvalid"));
      return;
    }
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
      await api("/items", {
        method: "POST",
        body: JSON.stringify({
          name,
          category,
          location,
          unit,
          quantity: qty,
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

  return (
    <>
      <h1>{shop ? t("itemForm.titleShop") : t("itemForm.title")}</h1>
      {error ? <Alert kind="error" text={error} /> : null}
      <form className="panel form-grid" onSubmit={onSubmit}>
        <div className="full">
          <label htmlFor="name">{t("itemForm.name")}</label>
          <input
            id="name"
            maxLength={80}
            required
            placeholder={t("itemForm.namePlaceholder")}
            value={name}
            onChange={(event) => setName(event.target.value)}
          />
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
          <label htmlFor="quantity">{t("itemForm.quantity")}</label>
          <input
            id="quantity"
            inputMode="decimal"
            required
            placeholder={t("itemForm.quantityPlaceholder")}
            value={quantity}
            onChange={(event) => setQuantity(event.target.value)}
          />
        </div>
        <div>
          <label htmlFor="threshold">{t("itemForm.threshold")}</label>
          <input
            id="threshold"
            inputMode="decimal"
            required
            placeholder={t("itemForm.thresholdPlaceholder")}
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
    </>
  );
}
