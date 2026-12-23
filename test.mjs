import assert from "node:assert/strict";
import { randomBytes } from "node:crypto";
const base = "http://127.0.0.1:8080/api/";
async function api(
  token,
  path,
  data,
  method = data ? "POST" : "GET",
  expected = 200,
) {
  const res = await fetch(base + path, {
    method,
    headers: {
      "Content-Type": "application/json",
      Authorization: "Bearer " + token,
    },
    body: JSON.stringify(data),
  });
  if (expected === null) return res.status;
  assert.equal(res.status, expected, path + " returned " + res.status);
  const text = await res.text();
  return text ? JSON.parse(text) : null;
}
const login = async () =>
  (
    await api("", "auth/register", {
      username: "test_" + randomBytes(6).toString("hex"),
      password: randomBytes(12).toString("hex"),
      admin: true,
    })
  ).token;
const a = await login(),
  b = await login();
const admin = (
  await api("", "auth/login", {
    username: "admin",
    password: process.env.ADMIN_PASSWORD,
  })
).token;
const draft = {
  title: "Last copy " + Date.now(),
  genre: "Test",
  author: "Test Author",
  price: 99,
  stock: 1,
};
await api(a, "admin/books", draft, "POST", 403);
await api("", "cart", undefined, "GET", 401);
assert.equal(
  (await api("", "books?term=orbit&genre=Sci-fi&available=true&budget=470"))
    .length,
  1,
);
const book = await api(admin, "admin/books", draft);
const item = "cart/" + book.id;
await api(a, item, { quantity: 2 }, "PUT", 409);
for (const t of [a, b]) await api(t, item, { quantity: 1 }, "PUT");
const quote = [{ id: book.id, quantity: 1, price: 99 }];
const states = await Promise.all(
  [a, b].map((t) => api(t, "orders", quote, "POST", null)),
);
assert.deepEqual([...states].sort(), [200, 409]);
const winner = states[0] === 200 ? a : b,
  loser = winner === a ? b : a;
assert.equal((await api(winner, "cart")).total, 0);
assert.equal((await api(loser, "orders")).length, 0);
const lookup = async () =>
  (await api("", "books?term=" + encodeURIComponent(draft.title)))[0];
const sold = await lookup();
assert.equal(sold.stock, 0);
await api(
  admin,
  "admin/books/" + book.id,
  { price: 125, stock: 2, revision: sold.revision },
  "PUT",
);
await api(loser, "orders", quote, "POST", 409);
assert.equal((await api(winner, "orders"))[0].total, 99);
assert.equal((await api(loser, "cart")).total, 125);
await api(loser, item, { quantity: 0 }, "PUT");
assert.equal((await api(loser, "cart")).total, 0);
console.log(
  "PASS search, roles, simultaneous checkout, stock, cart, price changes and private receipts",
);
