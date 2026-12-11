const express = require('express');
const { list, detail, create, update, remove } = require('../controllers/manhwaController');
const { verifyToken, requireRole } = require('../middleware/auth');

const router = express.Router();

// Semua pengguna yang login boleh melihat, mencari, dan memfilter.
router.get('/', verifyToken, list);
router.get('/:id', verifyToken, detail);

// Hanya Admin yang boleh mengubah data.
router.post('/', verifyToken, requireRole('admin'), create);
router.put('/:id', verifyToken, requireRole('admin'), update);
router.delete('/:id', verifyToken, requireRole('admin'), remove);

module.exports = router;