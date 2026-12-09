const { body, param, query } = require('express-validator');

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga').isInt({ min: 1 }).withMessage('Harga harus berupa bilangan bulat lebih dari 0'),
  body('tanggal_lahir').optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = exports.createHewan;

exports.idHewan = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan tidak valid'),
];

exports.searchHewan = [
  query('q').optional().isString().withMessage('Kata kunci pencarian harus berupa teks')
    .trim().isLength({ max: 100 })
    .withMessage('Kata kunci pencarian maksimal 100 karakter'),
];
