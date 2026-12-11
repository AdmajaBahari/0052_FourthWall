const express = require('express');
const { list, create, update, remove } = require('../controllers/genreController');
const { verifyToken, requireRole } = require('../middleware/auth');

const router = express.Router();

// Semua pengguna yang login boleh melihat dan mencari.
router.get('/', verifyToken, list);

// Hanya Admin yang boleh mengubah data.
router.post('/', verifyToken, requireRole('admin'), create);
router.put('/:id', verifyToken, requireRole('admin'), update);
router.delete('/:id', verifyToken, requireRole('admin'), remove);

module.exports = router;