import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { isShopAdmin, useAuth } from "../auth";
import { Alert } from "../components/Alert";
import { Badge } from "../components/Badge";
import { formatDate, formatQty, formatVnd, parseDecimal, uiDateToIso } from "../format";
import { label, t } from "../i18n";
import { MOVEMENTS, type Item } from "../types";

type StockType = (typeof MOVEMENTS)[number] | "SELL";

function initialType(preset: string | null, shopAdmin: boolean): StockType {
  if (preset === "DISCARD") {
    return "DISCARD";
  }
  if (preset === "SELL" && shopAdmin) {
    return "SELL";
  }
  return "CONSUME";
}

export function StockPage() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const shopAdmin = isShopAdmin(useAuth().user);
  const preset = params.get("type");
  const [item, setItem] = useState<Item | null>(null);
  const [type, setType] = useState<StockType>(() => initialType(preset, shopAdmin));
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
          if (preset === "SELL" && (body.catalog !== "SHOP" || !shopAdmin)) {
            setType("CONSUME");
          }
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
  }, [id, preset, shopAdmin]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!id) {
      return;
    }
    const parsed = parseDecimal(amount);
    if (type === "SELL") {
      if (parsed === null) {
        setError(t("stock.amountRequired"));
        return;
      }
      if (Number.isNaN(parsed)) {
        setError(t("stock.amountInvalid"));
        return;
      }
      setSaving(true);
      setError(null);
      try {
        await api(`/items/${id}/sell`, { method: "POST", body: JSON.stringify({ amount: parsed }) });
        navigate("/items");
      } catch (err) {
        setError(errorMessage(err));
      } finally {
        setSaving(false);
      }
      return;
    }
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
  const canSell = shop && shopAdmin;
  const selling = type === "SELL" && canSell;
  const types: StockType[] = canSell ? [...MOVEMENTS, "SELL"] : [...MOVEMENTS];
  const qty = parseDecimal(amount);
  const total = qty && !Number.isNaN(qty) ? qty * (item.sellPrice ?? 0) : 0;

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
        {selling ? (
          <p className="muted">
            {t("sell.price", { price: formatVnd(item.sellPrice ?? 0) })}
            {" · "}
            {t("sell.cost", { price: formatVnd(item.costPrice ?? 0) })}
          </p>
        ) : null}
        <label>{t("stock.type")}</label>
        <div className="choices">
          {types.map((code) => (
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
        <label htmlFor="amount">{selling ? t("stock.amountSell") : shop ? t("stock.amountShop") : t("stock.amount")}</label>
        <input
          id="amount"
          inputMode="decimal"
          placeholder={t("stock.amountPlaceholder")}
          value={amount}
          onChange={(event) => setAmount(event.target.value)}
        />
        {selling ? <p className="muted">{t("sell.total", { total: formatVnd(total) })}</p> : null}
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
        {selling ? null : (
          <>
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
          </>
        )}
        <div className="form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? t("common.saving") : selling ? t("sell.save") : t("stock.save")}
          </button>
          <Link className="btn btn-ghost btn-small" to="/items">
            {t("common.cancel")}
          </Link>
        </div>
      </form>
    </>
  );
}
