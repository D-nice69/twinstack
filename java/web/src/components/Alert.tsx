type AlertProps = {
  kind: "success" | "error" | "warn";
  text: string;
};

export function Alert({ kind, text }: AlertProps) {
  return (
    <p className={`alert alert-${kind}`} role={kind === "error" ? "alert" : undefined}>
      {text}
    </p>
  );
}
