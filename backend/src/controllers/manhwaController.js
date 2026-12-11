const { Op, ForeignKeyConstraintError } = require('sequelize');
const { Genre, Manhwa } = require('../models');

const STATUS_TERBIT = ['Ongoing', 'Tamat'];
const SERTAKAN_GENRE = [{ model: Genre, as: 'genre', attributes: ['id', 'nama'] }];

function teks(value) {
  return typeof value === 'string' ? value.trim() : '';
}

function keJson(m) {
  return {
    id: m.id,
    genreId: m.genre_id,
    genre: m.genre.nama,
    judul: m.judul,
    author: m.author,
    sinopsis: m.sinopsis,
    coverPath: m.cover_path,
    chapterTerbaru: m.chapter_terbaru,
    statusTerbit: m.status_terbit,
  };
}

// Mengembalikan { error } jika input salah, atau { data } jika valid.
async function bacaInput(body = {}) {
  const judul = teks(body.judul);
  const author = teks(body.author);
  const sinopsis = teks(body.sinopsis);
  const { genreId, chapterTerbaru, statusTerbit, coverPath } = body;

  if (!judul || judul.length > 200) return { error: 'Judul wajib diisi, maksimal 200 karakter' };
  if (!author || author.length > 150) return { error: 'Author wajib diisi, maksimal 150 karakter' };
  if (!sinopsis || sinopsis.length > 5000) return { error: 'Sinopsis wajib diisi, maksimal 5000 karakter' };
  if (!Number.isInteger(chapterTerbaru) || chapterTerbaru < 0 || chapterTerbaru > 100000) {
    return { error: 'Chapter terbaru harus angka 0 sampai 100000' };
  }
  if (!STATUS_TERBIT.includes(statusTerbit)) return { error: 'Status terbit harus Ongoing atau Tamat' };
  if (coverPath != null && (typeof coverPath !== 'string' || coverPath.length > 500)) {
    return { error: 'Path cover tidak valid' };
  }
  if (!Number.isInteger(genreId) || !(await Genre.findByPk(genreId))) {
    return { error: 'Genre tidak ditemukan' };
  }

  const data = {
    genre_id: genreId,
    judul,
    author,
    sinopsis,
    chapter_terbaru: chapterTerbaru,
    status_terbit: statusTerbit,
  };
  // Cover hanya diubah jika dikirim, supaya cover lama tidak hilang saat edit.
  if (coverPath !== undefined) data.cover_path = coverPath;

  return { data };
}

function tanganiError(res, err) {
  if (err instanceof ForeignKeyConstraintError) {
    return res.status(400).json({ message: 'Genre tidak ditemukan' });
  }
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}

// GET /api/manhwa?search=&genreId=
async function list(req, res) {
  try {
    const where = {};
    const search = teks(req.query.search);
    if (search) where.judul = { [Op.like]: `%${search}%` };

    if (req.query.genreId !== undefined) {
      const genreId = Number(req.query.genreId);
      if (!Number.isInteger(genreId) || genreId < 1) {
        return res.status(400).json({ message: 'genreId tidak valid' });
      }
      where.genre_id = genreId;
    }

    const daftar = await Manhwa.findAll({ where, include: SERTAKAN_GENRE, order: [['judul', 'ASC']] });
    return res.json(daftar.map(keJson));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function detail(req, res) {
  try {
    const manhwa = await Manhwa.findByPk(req.params.id, { include: SERTAKAN_GENRE });
    if (!manhwa) return res.status(404).json({ message: 'Manhwa tidak ditemukan' });
    return res.json(keJson(manhwa));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function create(req, res) {
  try {
    const { data, error } = await bacaInput(req.body);
    if (error) return res.status(400).json({ message: error });

    const baru = await Manhwa.create(data);
    const manhwa = await Manhwa.findByPk(baru.id, { include: SERTAKAN_GENRE });
    return res.status(201).json(keJson(manhwa));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function update(req, res) {
  try {
    const manhwa = await Manhwa.findByPk(req.params.id);
    if (!manhwa) return res.status(404).json({ message: 'Manhwa tidak ditemukan' });

    const { data, error } = await bacaInput(req.body);
    if (error) return res.status(400).json({ message: error });

    await manhwa.update(data);
    await manhwa.reload({ include: SERTAKAN_GENRE });
    return res.json(keJson(manhwa));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function remove(req, res) {
  try {
    const manhwa = await Manhwa.findByPk(req.params.id);
    if (!manhwa) return res.status(404).json({ message: 'Manhwa tidak ditemukan' });

    await manhwa.destroy();
    return res.json({ message: 'Manhwa berhasil dihapus' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

module.exports = { list, detail, create, update, remove };