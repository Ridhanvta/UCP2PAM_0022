const { body } = require('express-validator');

module.exports = (allowedFields) => body().custom((value) => {
  if (value === null || typeof value !== 'object' || Array.isArray(value)) {
    throw new Error('Data harus berupa objek');
  }

  const unknownFields = Object.keys(value).filter((field) => !allowedFields.includes(field));
  if (unknownFields.length > 0) {
    throw new Error(`Field tidak dikenal: ${unknownFields.join(', ')}`);
  }
  return true;
});
