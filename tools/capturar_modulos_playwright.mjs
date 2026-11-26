import fs from "fs";
import path from "path";
import { chromium } from "playwright";

const base = process.env.CAP_BASE || "http://localhost:8080/ConcreteraUX";
const outDir = process.env.CAP_OUT || path.join("docs", "capturas_modulos");

const roles = [
  {
    key: "admin",
    username: "admin_demo",
    password: "123456",
    modules: [
      "admin_dashboard", "admin_pedidos", "admin_clientes", "admin_notaventa", "admin_reportes",
      "admin_inventarios", "mod_inventario_mp", "admin_produccion", "admin_flota", "admin_mantenimiento",
      "logistica_despacho", "logistica_pod", "logistica_devoluciones", "logistica_telemetria",
      "admin_usuarios", "admin_concreteras", "admin_rh", "admin_biia", "admin_rbac",
      "mod_admin_conta", "mod_personal", "mod_facturacion"
    ]
  },
  {
    key: "venta",
    username: "venta_demo",
    password: "123456",
    modules: [
      "venta_clientes", "venta_notaventa", "venta_formulas_precios", "venta_pagos", "venta_ventas", "venta_facturar"
    ]
  },
  {
    key: "contaduria",
    username: "conta_demo",
    password: "123456",
    modules: [
      "contaduria_notaventa", "contaduria_facturar", "contaduria_concreteras", "contaduria_inventarios",
      "contaduria_agregados", "contaduria_formulas_precios", "contaduria_personal",
      "contaduria_mantenimientos", "contaduria_consumo", "contaduria_adminconta", "contaduria_expedientes"
    ]
  },
  {
    key: "comprador",
    username: "comprador_demo",
    password: "123456",
    modules: [
      "comprador_ordenes", "comprador_recepcion", "comprador_flujo", "comprador_inventario", "comprador_consumo",
      "mod_inventario_mp", "logistica_despacho"
    ]
  },
  {
    key: "laboratorio",
    username: "lab_demo",
    password: "123456",
    modules: [
      "laboratorio_slump", "laboratorio_muestras", "laboratorio_formulas", "mod_inventario_mp"
    ]
  },
  {
    key: "gerente",
    username: "gerente_demo",
    password: "123456",
    modules: [
      "gerente_cronograma", "gerente_entradas", "gerente_dosificacion", "gerente_miconcretera", "gerente_inventario"
    ]
  }
];

function ensureDir(dir) {
  if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
}

async function login(page, username, password) {
  await page.goto(`${base}/`, { waitUntil: "domcontentloaded" });
  await page.fill("input[name='username']", username);
  await page.fill("input[name='password']", password);
  await page.evaluate(() => {
    const f = document.querySelector("form");
    if (f) f.submit();
  });
  try {
    await page.waitForURL(/\/app(\?|$)/, { timeout: 12000 });
  } catch {
    await page.waitForTimeout(2500);
  }
  if (!/\/app(\?|$)/.test(page.url())) {
    throw new Error(`Login no redirigio a /app. URL actual: ${page.url()}`);
  }
}

async function captureModule(page, role, moduleKey) {
  const target = `${base}/app?m=${encodeURIComponent(moduleKey)}`;
  await page.goto(target, { waitUntil: "domcontentloaded" });
  await page.waitForTimeout(1800);
  const out = path.join(outDir, `${role}__${moduleKey}.png`);
  await page.setViewportSize({ width: 1600, height: 950 });
  await page.screenshot({ path: out, fullPage: true });
  return out;
}

async function run() {
  ensureDir(outDir);
  const browser = await chromium.launch({ headless: true });
  const report = [];
  try {
    for (const r of roles) {
      const context = await browser.newContext({
        viewport: { width: 1600, height: 950 }
      });
      const page = await context.newPage();
      try {
        await login(page, r.username, r.password);
      } catch (e) {
        report.push({ role: r.key, module: "LOGIN", ok: false, error: String(e) });
        await context.close();
        continue;
      }
      for (const m of r.modules) {
        try {
          const file = await captureModule(page, r.key, m);
          report.push({ role: r.key, module: m, ok: true, file });
        } catch (e) {
          report.push({ role: r.key, module: m, ok: false, error: String(e) });
        }
      }
      await context.close();
    }
  } finally {
    await browser.close();
  }
  const reportPath = path.join(outDir, "_capturas_reporte.json");
  fs.writeFileSync(reportPath, JSON.stringify(report, null, 2), "utf8");
  console.log(`Capturas generadas en: ${outDir}`);
  console.log(`Reporte: ${reportPath}`);
}

run().catch((e) => {
  console.error(e);
  process.exit(1);
});
