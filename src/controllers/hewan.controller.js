const HewanService = require('../services/hewan.service');

function respondError(res, err) {
  const isValidationError = ['SequelizeValidationError', 'SequelizeUniqueConstraintError'].includes(err.name);
  const status = err.status || (isValidationError ? 400 : 500);
  if (status >= 500) console.error(err);
  return res.status(status).json({
    success: false,
    message: status >= 500 ? 'Terjadi kesalahan pada server' : err.message
  });
}

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll(req.query.q || '');
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    respondError(res, err);
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    respondError(res, err);
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    respondError(res, err);
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    respondError(res, err);
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    respondError(res, err);
  }
};
