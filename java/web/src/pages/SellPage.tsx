import { useEffect, useState, type FormEvent } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { api, errorMessage } from "../api";
import { Alert } from "../components/Alert";
import { formatQty, formatVnd, parseDecimal } from "../format";
import { t } from "../i18n";
import type { Item } from "../types";

export function SellPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [item, setItem] = useState<Item | null>(null);
  const [amount, setAmount] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!id) {
      return;
    }
    api<Item>(`/items/${id}`)
      .then(setItem)
      .catch((err: unknown) => setError(errorMessage(err)));
  }, [id]);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    if (!id || !item) {
      return;
    }
    const parsed = parseDecimal(amount);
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
  }

  if (error && !item) {
    return <Alert kind="error" text={error} />;
  }
  if (!item) {
    return <p className="muted">{t("common.loading")}</p>;
  }

  const qty = parseDecimal(amount);
  const total = qty && !Number.isNaN(qty) ? qty * (item.sellPrice ?? 0) : 0;

  return (
    <>
      <h1>{t("sell.title", { name: item.name })}</h1>
      <p className="muted">
        {t("sell.stock", { qty: formatQty(item.quantity, item.unit) })}
        {" · "}
        {t("sell.price", { price: formatVnd(item.sellPrice ?? 0) })}
        {" · "}
        {t("sell.cost", { price: formatVnd(item.costPrice ?? 0) })}
      </p>
      {error ? <Alert kind="error" text={error} /> : null}
      <form className="panel" onSubmit={(event) => void onSubmit(event)}>
        <label htmlFor="amount">{t("sell.amount")}</label>
        <input
          id="amount"
          inputMode="decimal"
          value={amount}
          onChange={(event) => setAmount(event.target.value)}
        />
        <p className="muted">{t("sell.total", { total: formatVnd(total) })}</p>
        <div className="form-actions">
          <button className="btn btn-primary" type="submit" disabled={saving}>
            {saving ? t("common.saving") : t("sell.save")}
          </button>
          <Link className="btn btn-ghost btn-small" to="/items">
            {t("common.cancel")}
          </Link>
        </div>
      </form>
    </>
  );
}
