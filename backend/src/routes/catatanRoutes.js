const express = require('express');
const { list, detail, create, update, remove } = require('../controllers/catatanController');
const { verifyToken, requireRole } = require('../middleware/auth');

const router = express.Router();

// Catatan hanya milik User; Admin tidak memiliki catatan pribadi.
router.use(verifyToken, requireRole('user'));

router.get('/', list);
router.get('/:id', detail);
router.post('/', create);
router.put('/:id', update);
router.delete('/:id', remove);

module.exports = router;
