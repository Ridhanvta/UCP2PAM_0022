const { body } = require('express-validator');
const onlyFields = require('./onlyFields');

const passwordLength = body('password')
  .isString().withMessage('Password harus berupa teks').bail()
  .isLength({ min: 8 }).withMessage('Password minimal 8 karakter').bail()
  .custom((value) => Buffer.byteLength(value, 'utf8') <= 72)
  .withMessage('Password maksimal 72 byte');

exports.register = [
  onlyFields(['username', 'email', 'password']),
  body('username')
    .isString().withMessage('Username harus berupa teks').bail()
    .notEmpty().withMessage('Username wajib diisi')
    .isLength({ min: 3, max: 50 }).withMessage('Username harus 3–50 karakter')
    .matches(/^[\p{L}\p{N}]+$/u)
    .withMessage('Username hanya boleh berisi huruf dan angka'),
  body('email').isString().withMessage('Email harus berupa teks').bail()
    .trim().isEmail().withMessage('Format email salah').bail()
    .isLength({ max: 254 }).withMessage('Email maksimal 254 karakter')
    .normalizeEmail(),
  passwordLength,
];

exports.login = [
  onlyFields(['email', 'password']),
  body('email').isString().withMessage('Email harus berupa teks').bail()
    .trim().isEmail().withMessage('Format email salah').bail()
    .isLength({ max: 254 }).withMessage('Email maksimal 254 karakter')
    .normalizeEmail(),
  body('password').isString().withMessage('Password harus berupa teks').bail()
    .notEmpty().withMessage('Password wajib diisi').bail()
    .custom((value) => Buffer.byteLength(value, 'utf8') <= 72)
    .withMessage('Password maksimal 72 byte'),
];
