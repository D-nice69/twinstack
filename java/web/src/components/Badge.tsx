import { badgeClass } from "../format";
import { label } from "../i18n";

type BadgeProps = {
  status: string;
};

export function Badge({ status }: BadgeProps) {
  return <span className={`badge ${badgeClass(status)}`}>{label("expiryStatus", status)}</span>;
}
