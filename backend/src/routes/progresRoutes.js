const express = require('express');
const { list, ringkasan, detail, create, update, remove } = require('../controllers/progresController');
const { verifyToken, requireRole } = require('../middleware/auth');

const router = express.Router();

// Progres hanya milik User; Admin tidak memiliki progres baca.
router.use(verifyToken, requireRole('user'));

// '/ringkasan' harus di atas '/:id' supaya tidak dibaca sebagai id.
router.get('/ringkasan', ringkasan);
router.get('/', list);
router.get('/:id', detail);
router.post('/', create);
router.put('/:id', update);
router.delete('/:id', remove);

module.exports = router;