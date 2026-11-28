/**
 * main.tsx
 * Application entry point that renders the root App component.
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */
import {StrictMode} from "react";
import {createRoot} from "react-dom/client";
import "./index.css";
import App from "./App.tsx";
import {ThemeProvider} from "./components/ThemeProvider";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
      <ThemeProvider defaultTheme="dark" storageKey="vite-ui-theme">
        <App />
      </ThemeProvider>
  </StrictMode>,
);
