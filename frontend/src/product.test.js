import test from 'node:test'
import assert from 'node:assert/strict'
import { productPayload } from './product.js'
const valid = { barcode: ' 123 ', name: 'Tea', category: 'Food', price: '2.50', stockQuantity: '8' }
test('normalizes valid product data',()=>assert.deepEqual(productPayload(valid),{barcode:'123',name:'Tea',category:'Food',price:'2.50',stockQuantity:8}))
test('rejects invalid price and stock',()=> {
 for (const patch of [{price:'-1'},{price:'1.234'},{price:''},{stockQuantity:'-1'},{stockQuantity:'2.5'},{stockQuantity:'2147483648'},{name:' '}]) assert.throws(()=>productPayload({...valid,...patch}))
})
