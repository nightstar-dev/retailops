import { chromium } from 'playwright'
import assert from 'node:assert/strict'
const browser = await chromium.launch({ headless: true })
try {
  const page = await browser.newPage()
  const errors = []
  page.on('pageerror', err => errors.push(err.message))
  await page.goto('http://127.0.0.1:8081/')
  await page.getByLabel('Local API token').fill(process.env.RETAILOPS_API_TOKEN)
  await page.getByRole('button', { name: 'Load products' }).click()
  await page.getByText('Catalog refreshed.', { exact: true }).waitFor()
  const name = 'Synthetic smoke product'
  await page.getByLabel('Barcode', { exact: true }).fill('990000001')
  await page.getByLabel('Product name').fill(name)
  await page.getByLabel('Category').fill('Demo')
  await page.getByLabel('Price').fill('2.50')
  await page.getByLabel('Stock quantity').fill('7')
  await page.getByRole('button', { name: 'Save product' }).click()
  await page.getByText('Product saved.', { exact: true }).waitFor()
  let row = page.getByRole('row').filter({ hasText: name })
  await row.waitFor()
  assert.match(await row.innerText(), /990000001/)
  await row.getByRole('button', { name: 'Edit' }).click()
  await page.getByLabel('Stock quantity').fill('12')
  const [updated] = await Promise.all([
    page.waitForResponse(response => response.request().method() === 'PUT' && /\/api\/products\/\d+$/.test(response.url())),
    page.getByRole('button', { name: 'Save product' }).click()
  ])
  assert.equal(updated.status(), 200)
  assert.equal((await updated.json()).stockQuantity, 12)
  await row.locator('td').nth(4).filter({ hasText: /^12$/ }).waitFor()
  await page.getByText('Product saved.', { exact: true }).waitFor()
  assert.equal(await row.locator('td').nth(4).innerText(), '12')
  page.once('dialog', dialog => dialog.accept())
  await row.getByRole('button', { name: 'Delete' }).click()
  await page.getByText('Product deleted.', { exact: true }).waitFor()
  await row.waitFor({ state: 'detached' })
  assert.equal(await row.count(), 0)
  assert.deepEqual(errors, [])
  console.log('RetailOps browser CRUD smoke test passed.')
} finally { await browser.close() }
