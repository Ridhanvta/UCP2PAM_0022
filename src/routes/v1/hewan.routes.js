const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');
const hewanValidation = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

router.use(authMiddleware);

router.get('/', hewanValidation.searchHewan, validate, hewanController.getMany);
router.get('/:id', hewanValidation.idHewan, validate, hewanController.getOne);
router.post('/', hewanValidation.createHewan, validate, hewanController.create);
router.put('/:id', hewanValidation.idHewan, hewanValidation.updateHewan, validate, hewanController.update);
router.delete('/:id', hewanValidation.idHewan, validate, hewanController.remove);

module.exports = router;
