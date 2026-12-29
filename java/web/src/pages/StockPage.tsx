import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { Badge } from "../components/Badge";
import { formatDate, formatQty, parseDecimal, uiDateToIso } from "../format";
import { label, t } from "../i18n";
import { MOVEMENTS, type Item } from "../types";

export function StockPage() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const preset = params.get("type");
  const [item, setItem] = useState<Item | null>(null);
  const [type, setType] = useState<(typeof MOVEMENTS)[number]>(
    preset === "DISCARD" ? "DISCARD" : "CONSUME",
  );
  const [amount, setAmount] = useState("");
  const [expiry, setExpiry] = useState("");
  const [reason, setReason] = useState("");
  const [confirm, setConfirm] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!id) {
      return;
    }
    let cancelled = false;
    api<Item>(`/items/${id}`)
      .then((body) => {
        if (!cancelled) {
          setItem(body);
          setExpiry(
            body.expiryStatus === "EXPIRED" ? "" : body.expiryDate ? formatDate(body.expiryDate) : "",
          );
        }
      })
      .catch((err: unknown) => {
        if (!cancelled) {
          setError(errorMessage(err));
        }
      });
    return () => {
      cancelled = true;
    };
  }, [id]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!id) {
      return;
    }
    const parsed = parseDecimal(amount);
    const body: Record<string, unknown> = {
      type,
      reason: reason.trim() ? reason.trim() : null,
      confirm,
    };
    const shopWaste = type === "DISCARD" && item?.catalog === "SHOP";
    if (type === "ADJUST") {
      if (parsed === null) {
        setError(t("stock.amountRequired"));
        return;
      }
      if (Number.isNaN(parsed)) {
        setError(t("stock.amountInvalid"));
        return;
      }
      body.countedQuantity = parsed;
    } else if (type !== "DISCARD" || shopWaste) {
      if (parsed === null) {
        setError(t("stock.amountRequired"));
        return;
      }
      if (Number.isNaN(parsed)) {
        setError(t("stock.amountInvalid"));
        return;
      }
      body.amount = parsed;
    }
    if (type === "IN") {
      const expiryDate = uiDateToIso(expiry);
      if (expiryDate === "") {
        setError(t("stock.expiryInvalid"));
        return;
      }
      if (item?.expiryStatus === "EXPIRED" && !expiryDate) {
        setError(t("stock.expiryRequired"));
        return;
      }
      if (expiryDate) {
        body.expiryDate = expiryDate;
      }
    }
    setSaving(true);
    setError(null);
    try {
      await api(`/items/${id}/stock`, { method: "POST", body: JSON.stringify(body) });
      navigate("/items");
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  if (error && !item) {
    return <Alert kind="error" text={error} />;
  }
  if (!item) {
    return <p className="muted">{t("common.loading")}</p>;
  }

  const shop = item.catalog === "SHOP";

  return (
    <>
      <h1>{t("stock.title", { name: item.name })}</h1>
      {error ? <Alert kind="error" text={error} /> : null}
      <form className="panel" onSubmit={onSubmit}>
        <p className="muted">
          {t("stock.current")} <strong>{formatQty(item.quantity, item.unit)}</strong>
          {" · "}
          {t("stock.expiry")} <span>{formatDate(item.expiryDate)}</span>{" "}
          <Badge status={item.expiryStatus} />
        </p>
        <label>{t("stock.type")}</label>
        <div className="choices">
          {MOVEMENTS.map((code) => (
            <label key={code}>
              <input
                type="radio"
                name="type"
                value={code}
                checked={type === code}
                onChange={() => setType(code)}
              />
              <span>{shop && code === "DISCARD" ? t("movement.WASTE") : label("movement", code)}</span>
            </label>
          ))}
        </div>
        <label htmlFor="amount">{shop ? t("stock.amountShop") : t("stock.amount")}</label>
        <input
          id="amount"
          inputMode="decimal"
          placeholder={t("stock.amountPlaceholder")}
          value={amount}
          onChange={(event) => setAmount(event.target.value)}
        />
        {type === "IN" ? (
          <>
            <label htmlFor="expiry">{t("stock.expiryNew")}</label>
            <input
              id="expiry"
              placeholder={t("itemForm.expiryPlaceholder")}
              value={expiry}
              onChange={(event) => setExpiry(event.target.value)}
            />
          </>
        ) : null}
        <label htmlFor="reason">{t("stock.reason")}</label>
        <input
          id="reason"
          maxLength={200}
          placeholder={t("stock.reasonPlaceholder")}
          value={reason}
          onChange={(event) => setReason(event.target.value)}
        />
        <label className="choices">
          <span>
            <input type="checkbox" checked={confirm} onChange={(event) => setConfirm(event.target.checked)} />
            {shop ? t("stock.confirmWaste") : t("stock.confirm")}
          </span>
        </label>
        <div className="form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? t("common.saving") : t("stock.save")}
          </button>
          <Link className="btn btn-ghost btn-small" to="/items">
            {t("common.cancel")}
          </Link>
        </div>
      </form>
    </>
  );
}
