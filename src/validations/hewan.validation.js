const { body, param, query } = require('express-validator');
const onlyFields = require('./onlyFields');

exports.createHewan = [
  onlyFields(['nama', 'jenis', 'tanggal_lahir', 'harga', 'status']),
  body('nama').isString().withMessage('Nama hewan harus berupa teks').bail()
    .custom((value) => value.trim().length > 0)
    .withMessage('Nama hewan wajib diisi').bail()
    .matches(/^[\p{L}\p{N} ]+$/u)
    .withMessage('Nama hewan hanya boleh berisi huruf, angka, dan spasi').bail()
    .trim().isLength({ max: 255 }).withMessage('Nama hewan maksimal 255 karakter'),
  body('jenis').isString().withMessage('Jenis hewan harus berupa teks').bail()
    .trim().notEmpty().withMessage('Jenis hewan wajib diisi').bail()
    .isLength({ max: 255 }).withMessage('Jenis hewan maksimal 255 karakter'),
  body('harga').isInt({ min: 1, max: 2147483647 })
    .withMessage('Harga harus bilangan bulat antara 1 dan 2147483647'),
  body('tanggal_lahir').optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)').bail()
    .custom((value) => value <= new Date().toISOString().slice(0, 10))
    .withMessage('Tanggal lahir tidak boleh di masa depan'),
  body('status').optional().isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = exports.createHewan;

exports.idHewan = [
  param('id').isInt({ min: 1, max: 2147483647 }).withMessage('ID hewan tidak valid'),
];

exports.searchHewan = [
  query('q').optional().isString().withMessage('Kata kunci pencarian harus berupa teks')
    .trim().isLength({ max: 100 })
    .withMessage('Kata kunci pencarian maksimal 100 karakter'),
];
