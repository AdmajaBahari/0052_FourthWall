const { Op } = require('sequelize');
const { Manhwa, Catatan } = require('../models');

const SERTAKAN_MANHWA = [{ model: Manhwa, as: 'manhwa', attributes: ['id', 'judul'] }];

function teks(value) {
  return typeof value === 'string' ? value.trim() : '';
}

function keJson(c) {
  return {
    id: c.id,
    manhwaId: c.manhwa_id,
    manhwaJudul: c.manhwa.judul,
    judul: c.judul,
    isi: c.isi,
  };
}

function bacaCatatan(body = {}) {
  const judul = teks(body.judul);
  const isi = teks(body.isi);

  if (!judul || judul.length > 200) return { error: 'Judul wajib diisi, maksimal 200 karakter' };
  if (!isi || isi.length > 10000) return { error: 'Isi wajib diisi, maksimal 10000 karakter' };
  return { data: { judul, isi } };
}

function tanganiError(res, err) {
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}

// GET /api/catatan?search=&manhwaId=
async function list(req, res) {
  try {
    // Selalu dibatasi ke pemilik (REQ-CTT-3).
    const where = { user_id: req.user.id };

    if (req.query.manhwaId !== undefined) {
      const manhwaId = Number(req.query.manhwaId);
      if (!Number.isInteger(manhwaId) || manhwaId < 1) {
        return res.status(400).json({ message: 'manhwaId tidak valid' });
      }
      where.manhwa_id = manhwaId;
    }

    // Pencarian pada judul atau isi (REQ-CTT-2).
    const search = teks(req.query.search);
    if (search) {
      where[Op.or] = [
        { judul: { [Op.like]: `%${search}%` } },
        { isi: { [Op.like]: `%${search}%` } },
      ];
    }

    const daftar = await Catatan.findAll({
      where,
      include: SERTAKAN_MANHWA,
      order: [['id', 'DESC']],
    });
    return res.json(daftar.map(keJson));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function detail(req, res) {
  try {
    const catatan = await Catatan.findOne({
      where: { id: req.params.id, user_id: req.user.id },
      include: SERTAKAN_MANHWA,
    });
    if (!catatan) return res.status(404).json({ message: 'Catatan tidak ditemukan' });
    return res.json(keJson(catatan));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// POST /api/catatan  { manhwaId, judul, isi }
async function create(req, res) {
  try {
    const { manhwaId } = req.body || {};
    if (!Number.isInteger(manhwaId) || !(await Manhwa.findByPk(manhwaId))) {
      return res.status(400).json({ message: 'Manhwa tidak ditemukan' });
    }

    const { data, error } = bacaCatatan(req.body);
    if (error) return res.status(400).json({ message: error });

    const baru = await Catatan.create({
      ...data,
      user_id: req.user.id,
      manhwa_id: manhwaId,
    });
    const lengkap = await Catatan.findByPk(baru.id, { include: SERTAKAN_MANHWA });
    return res.status(201).json(keJson(lengkap));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// PUT /api/catatan/:id  { judul, isi }
async function update(req, res) {
  try {
    const catatan = await Catatan.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!catatan) return res.status(404).json({ message: 'Catatan tidak ditemukan' });

    const { data, error } = bacaCatatan(req.body);
    if (error) return res.status(400).json({ message: error });

    await catatan.update(data);
    const lengkap = await Catatan.findByPk(catatan.id, { include: SERTAKAN_MANHWA });
    return res.json(keJson(lengkap));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function remove(req, res) {
  try {
    const catatan = await Catatan.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!catatan) return res.status(404).json({ message: 'Catatan tidak ditemukan' });

    await catatan.destroy();
    return res.json({ message: 'Catatan berhasil dihapus' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

module.exports = { list, detail, create, update, remove };