export function productPayload(form) {
  const barcode = form.barcode.trim(), name = form.name.trim(), category = form.category.trim()
  const price = form.price.trim(), stock = form.stockQuantity.trim()
  if (!barcode || barcode.length > 64 || !name || name.length > 150 || !category || category.length > 100)
    throw new Error('Provide valid barcode, name and category.')
  if (!/^\d{1,10}(\.\d{1,2})?$/.test(price)) throw new Error('Enter a nonnegative price with up to two decimals.')
  if (!/^\d+$/.test(stock) || Number(stock) > 2147483647) throw new Error('Enter a valid nonnegative stock quantity.')
  return { barcode, name, category, price, stockQuantity: Number(stock) }
}
