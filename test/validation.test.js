const test = require('node:test');
const assert = require('node:assert/strict');
const { validationResult } = require('express-validator');
const auth = require('../src/validations/auth.validation');
const hewan = require('../src/validations/hewan.validation');

async function errorsFor(chains, data) {
  const req = { body: {}, params: {}, query: {}, ...data };
  for (const chain of chains) await chain.run(req);
  return validationResult(req).array();
}

const validAccount = {
  username: 'peternak01',
  email: 'peternak@example.com',
  password: 'rahasia123'
};

const validHewan = {
  nama: 'Sapi Bali',
  jenis: 'Sapi',
  harga: 1000000,
  tanggal_lahir: '2024-05-15',
  status: 'tersedia'
};

test('registrasi menerima data valid dan menormalisasi email', async () => {
  const req = { body: { ...validAccount, email: '  PETernak@Example.com  ' } };
  assert.deepEqual(await errorsFor(auth.register, req), []);
  assert.equal(req.body.email, 'peternak@example.com');
});

test('registrasi menerima batas panjang username dan password', async () => {
  assert.deepEqual(await errorsFor(auth.register, {
    body: { ...validAccount, username: 'a'.repeat(50), password: 'a'.repeat(72) }
  }), []);
});

test('registrasi menerima huruf Unicode dan angka pada username', async () => {
  assert.deepEqual(await errorsFor(auth.register, {
    body: { ...validAccount, username: 'PeternakÉ12' }
  }), []);
});

for (const [name, changes] of [
  ['username kosong', { username: '   ' }],
  ['username terlalu pendek', { username: 'ab' }],
  ['username mengandung spasi', { username: 'peternak satu' }],
  ['username dengan spasi di tepi', { username: ' peternak01 ' }],
  ['username mengandung garis bawah', { username: 'peternak_01' }],
  ['username mengandung tanda hubung', { username: 'peternak-01' }],
  ['username mengandung titik', { username: 'peternak.01' }],
  ['username mengandung simbol at', { username: 'peternak@01' }],
  ['username mengandung emoji', { username: 'peternak🐑' }],
  ['username terlalu panjang', { username: 'a'.repeat(51) }],
  ['username bukan teks', { username: 123 }],
  ['email tidak valid', { email: 'bukan-email' }],
  ['email hilang', { email: undefined }],
  ['email terlalu panjang', { email: `${'a'.repeat(247)}@x.id` }],
  ['password terlalu pendek', { password: '1234567' }],
  ['password lebih dari 72 byte', { password: 'a'.repeat(73) }],
  ['password multibyte lebih dari 72 byte', { password: 'é'.repeat(37) }],
  ['field tambahan', { id: 'diubah' }]
]) {
  test(`registrasi menolak ${name}`, async () => {
    assert.notEqual((await errorsFor(auth.register, { body: { ...validAccount, ...changes } })).length, 0);
  });
}

test('login menerima data valid', async () => {
  assert.deepEqual(await errorsFor(auth.login, { body: { email: validAccount.email, password: validAccount.password } }), []);
});

test('registrasi menolak body berupa array', async () => {
  assert.notEqual((await errorsFor(auth.register, { body: [validAccount] })).length, 0);
});

for (const [name, changes] of [
  ['email tidak valid', { email: 'salah' }],
  ['password kosong', { password: '' }],
  ['password bukan teks', { password: 123 }],
  ['password lebih dari 72 byte', { password: 'a'.repeat(73) }]
]) {
  test(`login menolak ${name}`, async () => {
    const body = { email: validAccount.email, password: validAccount.password, ...changes };
    assert.notEqual((await errorsFor(auth.login, { body })).length, 0);
  });
}

test('hewan menerima data wajib dan data lengkap yang valid', async () => {
  assert.deepEqual(await errorsFor(hewan.createHewan, { body: validHewan }), []);
  assert.deepEqual(await errorsFor(hewan.createHewan, { body: { nama: 'Kambing', jenis: 'Kambing', harga: 1 } }), []);
  assert.deepEqual(await errorsFor(hewan.createHewan, { body: { ...validHewan, tanggal_lahir: null, status: 'terjual' } }), []);
});

test('hewan menerima nama dengan huruf Unicode, angka, dan spasi', async () => {
  assert.deepEqual(await errorsFor(hewan.createHewan, {
    body: { ...validHewan, nama: 'Sapi Béla 2' }
  }), []);
});

test('hewan menerima batas panjang teks dan harga INTEGER', async () => {
  assert.deepEqual(await errorsFor(hewan.createHewan, {
    body: { ...validHewan, nama: 'a'.repeat(255), jenis: 'b'.repeat(255), harga: 2147483647 }
  }), []);
});

test('tanggal lahir hari ini diterima dan besok ditolak', async () => {
  const today = new Date();
  const tomorrow = new Date(today.getTime() + 24 * 60 * 60 * 1000);
  assert.deepEqual(await errorsFor(hewan.createHewan, {
    body: { ...validHewan, tanggal_lahir: today.toISOString().slice(0, 10) }
  }), []);
  assert.notEqual((await errorsFor(hewan.createHewan, {
    body: { ...validHewan, tanggal_lahir: tomorrow.toISOString().slice(0, 10) }
  })).length, 0);
});

for (const [name, changes] of [
  ['nama kosong', { nama: '   ' }],
  ['nama bukan teks', { nama: 123 }],
  ['nama mengandung garis bawah', { nama: 'Sapi_Bali' }],
  ['nama mengandung tanda hubung', { nama: 'Sapi-Bali' }],
  ['nama mengandung titik', { nama: 'Sapi.Bali' }],
  ['nama mengandung simbol at', { nama: 'Sapi@Bali' }],
  ['nama mengandung emoji', { nama: 'Sapi🐄' }],
  ['nama mengandung baris baru di tepi', { nama: '\nSapi Bali' }],
  ['nama mengandung tab di tepi', { nama: 'Sapi Bali\t' }],
  ['nama terlalu panjang', { nama: 'a'.repeat(256) }],
  ['nama hilang', { nama: undefined }],
  ['jenis kosong', { jenis: '   ' }],
  ['jenis bukan teks', { jenis: 123 }],
  ['jenis terlalu panjang', { jenis: 'a'.repeat(256) }],
  ['harga nol', { harga: 0 }],
  ['harga negatif', { harga: -1 }],
  ['harga desimal', { harga: 1.5 }],
  ['harga bukan angka', { harga: 'mahal' }],
  ['harga hilang', { harga: undefined }],
  ['harga melebihi INTEGER database', { harga: 2147483648 }],
  ['tanggal tidak valid', { tanggal_lahir: '2024-02-30' }],
  ['tanggal salah format', { tanggal_lahir: '15/05/2024' }],
  ['tanggal kosong', { tanggal_lahir: '' }],
  ['tanggal masa depan', { tanggal_lahir: '9999-12-31' }],
  ['status di luar pilihan', { status: 'hilang' }],
  ['field tambahan', { id: 10 }]
]) {
  test(`buat dan ubah hewan menolak ${name}`, async () => {
    const body = { ...validHewan, ...changes };
    assert.notEqual((await errorsFor(hewan.createHewan, { body })).length, 0);
    assert.notEqual((await errorsFor(hewan.updateHewan, { body })).length, 0);
  });
}

test('ubah hewan memerlukan semua field wajib', async () => {
  assert.notEqual((await errorsFor(hewan.updateHewan, { body: { nama: 'Baru' } })).length, 0);
});

test('hewan menolak body berupa array', async () => {
  assert.notEqual((await errorsFor(hewan.createHewan, { body: [validHewan] })).length, 0);
});

for (const [id, valid] of [['1', true], ['0', false], ['abc', false], ['2147483648', false]]) {
  test(`ID hewan ${id} ${valid ? 'diterima' : 'ditolak'}`, async () => {
    const errors = await errorsFor(hewan.idHewan, { params: { id } });
    assert.equal(errors.length === 0, valid);
  });
}

for (const [name, q, valid] of [
  ['tanpa kata kunci', undefined, true],
  ['100 karakter', 'a'.repeat(100), true],
  ['101 karakter', 'a'.repeat(101), false],
  ['bukan teks', 42, false]
]) {
  test(`pencarian ${name} ${valid ? 'diterima' : 'ditolak'}`, async () => {
    const errors = await errorsFor(hewan.searchHewan, { query: q === undefined ? {} : { q } });
    assert.equal(errors.length === 0, valid);
  });
}
