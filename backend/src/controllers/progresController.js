const { Op, UniqueConstraintError, QueryTypes } = require('sequelize');
const sequelize = require('../config/database');
const { User, Genre, Manhwa, ProgresBaca } = require('../models');

const STATUS = ['Reading', 'Completed', 'On Hold', 'Dropped'];
const ZONA_WIB = 'Asia/Jakarta';

const SERTAKAN_MANHWA = [{
  model: Manhwa,
  as: 'manhwa',
  include: [{ model: Genre, as: 'genre', attributes: ['id', 'nama'] }],
}];

function teks(value) {
  return typeof value === 'string' ? value.trim() : '';
}

function keJson(p) {
  return {
    id: p.id,
    manhwaId: p.manhwa_id,
    judul: p.manhwa.judul,
    genre: p.manhwa.genre.nama,
    coverPath: p.manhwa.cover_path,
    chapterTerbaru: p.manhwa.chapter_terbaru,
    statusTerbit: p.manhwa.status_terbit,
    chapterTerakhir: p.chapter_terakhir,
    status: p.status,
  };
}

function bacaProgres(body = {}) {
  const { chapterTerakhir, status } = body;

  if (!Number.isInteger(chapterTerakhir) || chapterTerakhir < 0 || chapterTerakhir > 100000) {
    return { error: 'Chapter terakhir harus angka 0 sampai 100000' };
  }
  if (!STATUS.includes(status)) {
    return { error: 'Status harus Reading, Completed, On Hold, atau Dropped' };
  }
  return { data: { chapter_terakhir: chapterTerakhir, status } };
}

// ---- Streak membaca (REQ-PRG-8), pergantian hari memakai WIB ----

function hariWib() {
  const hariIni = new Intl.DateTimeFormat('en-CA', { timeZone: ZONA_WIB }).format(new Date());
  const [y, m, d] = hariIni.split('-').map(Number);
  const kemarin = new Date(Date.UTC(y, m - 1, d - 1)).toISOString().slice(0, 10);
  return { hariIni, kemarin };
}

// Dipanggil setiap kali chapter atau status progres diperbarui.
async function catatAktivitas(userId, transaction) {
  const { hariIni, kemarin } = hariWib();
  const user = await User.findByPk(userId, { transaction, lock: transaction.LOCK.UPDATE });
  if (!user) return;

  // Pembaruan berikutnya pada hari yang sama tidak menambah hitungan.
  if (user.tanggal_aktif_terakhir === hariIni) return;

  user.streak_saat_ini = user.tanggal_aktif_terakhir === kemarin ? user.streak_saat_ini + 1 : 1;
  user.tanggal_aktif_terakhir = hariIni;
  await user.save({ transaction });
}

// Streak yang ditampilkan: 0 jika terakhir aktif lebih lama dari kemarin atau belum pernah.
function streakTampil(user) {
  const { hariIni, kemarin } = hariWib();
  const terakhir = user.tanggal_aktif_terakhir;
  return terakhir === hariIni || terakhir === kemarin ? user.streak_saat_ini : 0;
}

function tanganiError(res, err) {
  if (err instanceof UniqueConstraintError) {
    return res.status(409).json({ message: 'Progres untuk manhwa ini sudah ada' });
  }
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}

// GET /api/progres?search=&status=
async function list(req, res) {
  try {
    const where = { user_id: req.user.id };

    if (req.query.status !== undefined) {
      if (!STATUS.includes(req.query.status)) {
        return res.status(400).json({ message: 'Status tidak valid' });
      }
      where.status = req.query.status;
    }

    const search = teks(req.query.search);
    if (search) where['$manhwa.judul$'] = { [Op.like]: `%${search}%` };

    const daftar = await ProgresBaca.findAll({
      where,
      include: SERTAKAN_MANHWA,
      order: [[{ model: Manhwa, as: 'manhwa' }, 'judul', 'ASC']],
    });
    return res.json(daftar.map(keJson));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// GET /api/progres/ringkasan
async function ringkasan(req, res) {
  try {
    const userId = req.user.id;
    const [reading, completed, catatan, user] = await Promise.all([
      ProgresBaca.count({ where: { user_id: userId, status: 'Reading' } }),
      ProgresBaca.count({ where: { user_id: userId, status: 'Completed' } }),
      sequelize.query('SELECT COUNT(*) AS jumlah FROM catatan WHERE user_id = :userId', {
        replacements: { userId },
        type: QueryTypes.SELECT,
      }),
      User.findByPk(userId),
    ]);

    if (!user) return res.status(404).json({ message: 'User tidak ditemukan' });

    return res.json({
      reading,
      completed,
      catatan: Number(catatan[0].jumlah),
      streak: streakTampil(user),
    });
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function detail(req, res) {
  try {
    const progres = await ProgresBaca.findOne({
      where: { id: req.params.id, user_id: req.user.id },
      include: SERTAKAN_MANHWA,
    });
    if (!progres) return res.status(404).json({ message: 'Progres tidak ditemukan' });
    return res.json(keJson(progres));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// POST /api/progres  { manhwaId, chapterTerakhir, status }
async function create(req, res) {
  try {
    const { manhwaId } = req.body || {};
    if (!Number.isInteger(manhwaId) || !(await Manhwa.findByPk(manhwaId))) {
      return res.status(400).json({ message: 'Manhwa tidak ditemukan' });
    }

    const { data, error } = bacaProgres(req.body);
    if (error) return res.status(400).json({ message: error });

    const baru = await sequelize.transaction(async (t) => {
      const progres = await ProgresBaca.create(
        { ...data, user_id: req.user.id, manhwa_id: manhwaId },
        { transaction: t }
      );
      await catatAktivitas(req.user.id, t);
      return progres;
    });

    const lengkap = await ProgresBaca.findByPk(baru.id, { include: SERTAKAN_MANHWA });
    return res.status(201).json(keJson(lengkap));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// PUT /api/progres/:id  { chapterTerakhir, status }
async function update(req, res) {
  try {
    const progres = await ProgresBaca.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!progres) return res.status(404).json({ message: 'Progres tidak ditemukan' });

    const { data, error } = bacaProgres(req.body);
    if (error) return res.status(400).json({ message: error });

    const berubah = data.chapter_terakhir !== progres.chapter_terakhir
      || data.status !== progres.status;

    await sequelize.transaction(async (t) => {
      await progres.update(data, { transaction: t });
      if (berubah) await catatAktivitas(req.user.id, t);
    });

    const lengkap = await ProgresBaca.findByPk(progres.id, { include: SERTAKAN_MANHWA });
    return res.json(keJson(lengkap));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function remove(req, res) {
  try {
    const progres = await ProgresBaca.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!progres) return res.status(404).json({ message: 'Progres tidak ditemukan' });

    await progres.destroy();
    return res.json({ message: 'Progres berhasil dihapus' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

module.exports = { list, ringkasan, detail, create, update, remove };