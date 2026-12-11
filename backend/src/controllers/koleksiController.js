const { Op } = require('sequelize');
const { Koleksi, KoleksiManhwa, Manhwa, Genre } = require('../models');

function teks(value) {
  return typeof value === 'string' ? value.trim() : '';
}

function bacaKoleksi(body = {}) {
  const nama = teks(body.nama);
  const deskripsi = teks(body.deskripsi);

  if (!nama || nama.length > 150) {
    return { error: 'Nama koleksi wajib diisi, maksimal 150 karakter' };
  }
  if (deskripsi.length > 2000) {
    return { error: 'Deskripsi maksimal 2000 karakter' };
  }
  return { data: { nama, deskripsi: deskripsi || null } };
}

function manhwaKeJson(m) {
  return {
    id: m.id,
    genreId: m.genre_id,
    genre: m.genre ? m.genre.nama : '',
    judul: m.judul,
    author: m.author,
    sinopsis: m.sinopsis,
    coverPath: m.cover_path,
    chapterTerbaru: m.chapter_terbaru,
    statusTerbit: m.status_terbit,
  };
}

function ringkasKeJson(k) {
  const daftarManhwa = Array.isArray(k.manhwa) ? k.manhwa : [];
  const coverPertama = daftarManhwa.find((m) => m.cover_path)?.cover_path || null;
  return {
    id: k.id,
    nama: k.nama,
    deskripsi: k.deskripsi || '',
    jumlahManhwa: daftarManhwa.length,
    manhwaIds: daftarManhwa.map((m) => m.id),
    coverPath: coverPertama,
  };
}

function tanganiError(res, err) {
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}

// GET /api/koleksi?search=
async function list(req, res) {
  try {
    const where = { user_id: req.user.id };
    const search = teks(req.query.search);
    if (search) {
      where.nama = { [Op.like]: `%${search}%` };
    }

    const daftar = await Koleksi.findAll({
      where,
      include: [
        {
          model: Manhwa,
          as: 'manhwa',
          attributes: ['id', 'cover_path'],
          through: { attributes: [] },
        },
      ],
      order: [['id', 'DESC']],
    });

    return res.json(daftar.map(ringkasKeJson));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// GET /api/koleksi/:id
async function detail(req, res) {
  try {
    const koleksi = await Koleksi.findOne({
      where: { id: req.params.id, user_id: req.user.id },
      include: [
        {
          model: Manhwa,
          as: 'manhwa',
          through: { attributes: [] },
          include: [{ model: Genre, as: 'genre', attributes: ['id', 'nama'] }],
        },
      ],
    });
    if (!koleksi) return res.status(404).json({ message: 'Koleksi tidak ditemukan' });

    const daftarManhwa = Array.isArray(koleksi.manhwa) ? koleksi.manhwa : [];
    return res.json({
      id: koleksi.id,
      nama: koleksi.nama,
      deskripsi: koleksi.deskripsi || '',
      manhwa: daftarManhwa.map(manhwaKeJson),
    });
  } catch (err) {
    return tanganiError(res, err);
  }
}

// POST /api/koleksi  { nama, deskripsi }
async function create(req, res) {
  try {
    const { data, error } = bacaKoleksi(req.body);
    if (error) return res.status(400).json({ message: error });

    const baru = await Koleksi.create({
      ...data,
      user_id: req.user.id,
    });
    return res.status(201).json(ringkasKeJson(baru));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// PUT /api/koleksi/:id  { nama, deskripsi }
async function update(req, res) {
  try {
    const koleksi = await Koleksi.findOne({
      where: { id: req.params.id, user_id: req.user.id },
      include: [
        {
          model: Manhwa,
          as: 'manhwa',
          attributes: ['id', 'cover_path'],
          through: { attributes: [] },
        },
      ],
    });
    if (!koleksi) return res.status(404).json({ message: 'Koleksi tidak ditemukan' });

    const { data, error } = bacaKoleksi(req.body);
    if (error) return res.status(400).json({ message: error });

    await koleksi.update(data);
    return res.json(ringkasKeJson(koleksi));
  } catch (err) {
    return tanganiError(res, err);
  }
}

// DELETE /api/koleksi/:id
async function remove(req, res) {
  try {
    const koleksi = await Koleksi.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!koleksi) return res.status(404).json({ message: 'Koleksi tidak ditemukan' });

    await koleksi.destroy();
    return res.json({ message: 'Koleksi berhasil dihapus' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

// POST /api/koleksi/:id/manhwa  { manhwaId }
async function addManhwa(req, res) {
  try {
    const koleksi = await Koleksi.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!koleksi) return res.status(404).json({ message: 'Koleksi tidak ditemukan' });

    const manhwaId = Number(req.body?.manhwaId);
    if (!Number.isInteger(manhwaId) || !(await Manhwa.findByPk(manhwaId))) {
      return res.status(400).json({ message: 'Manhwa tidak ditemukan' });
    }

    await KoleksiManhwa.findOrCreate({
      where: { koleksi_id: koleksi.id, manhwa_id: manhwaId },
    });

    return res.status(201).json({ message: 'Manhwa ditambahkan ke koleksi' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

// DELETE /api/koleksi/:id/manhwa/:manhwaId
async function removeManhwa(req, res) {
  try {
    const koleksi = await Koleksi.findOne({
      where: { id: req.params.id, user_id: req.user.id },
    });
    if (!koleksi) return res.status(404).json({ message: 'Koleksi tidak ditemukan' });

    const manhwaId = Number(req.params.manhwaId);
    const deleted = await KoleksiManhwa.destroy({
      where: { koleksi_id: koleksi.id, manhwa_id: manhwaId },
    });
    if (!deleted) {
      return res.status(404).json({ message: 'Manhwa tidak ada di koleksi ini' });
    }

    return res.json({ message: 'Manhwa dikeluarkan dari koleksi' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

module.exports = { list, detail, create, update, remove, addManhwa, removeManhwa };
