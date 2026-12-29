import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import App from "./App";
import { AuthProvider } from "./auth";
import { LookupsProvider } from "./lookups";
import "./styles.css";
import { t } from "./i18n";
import { applyTheme, readTheme, ThemeProvider } from "./theme";

document.title = t("app.title");
applyTheme(readTheme());

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <ThemeProvider>
      <BrowserRouter>
        <AuthProvider>
          <LookupsProvider>
            <App />
          </LookupsProvider>
        </AuthProvider>
      </BrowserRouter>
    </ThemeProvider>
  </StrictMode>,
);
