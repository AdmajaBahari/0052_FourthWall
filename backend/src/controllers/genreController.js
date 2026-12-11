const { Op, UniqueConstraintError, ForeignKeyConstraintError } = require('sequelize');
const sequelize = require('../config/database');
const { Genre, Manhwa } = require('../models');

function bacaNama(body) {
  const nama = typeof body.nama === 'string' ? body.nama.trim() : '';
  return nama.length >= 2 && nama.length <= 100 ? nama : null;
}

function tanganiError(res, err) {
  if (err instanceof UniqueConstraintError) {
    return res.status(409).json({ message: 'Nama genre sudah ada' });
  }
  if (err instanceof ForeignKeyConstraintError) {
    return res.status(409).json({ message: 'Genre masih dipakai manhwa' });
  }
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}

// GET /api/genres?search=
async function list(req, res) {
  try {
    const search = typeof req.query.search === 'string' ? req.query.search.trim() : '';

    const genres = await Genre.findAll({
      where: search ? { nama: { [Op.like]: `%${search}%` } } : {},
      attributes: [
        'id',
        'nama',
        [sequelize.fn('COUNT', sequelize.col('manhwa.id')), 'jumlahManhwa'],
      ],
      include: [{ model: Manhwa, as: 'manhwa', attributes: [] }],
      group: ['Genre.id'],
      order: [['nama', 'ASC']],
      raw: true,
    });

    return res.json(genres.map((g) => ({
      id: g.id,
      nama: g.nama,
      jumlahManhwa: Number(g.jumlahManhwa),
    })));
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function create(req, res) {
  try {
    const nama = bacaNama(req.body);
    if (!nama) {
      return res.status(400).json({ message: 'Nama genre harus 2 sampai 100 karakter' });
    }

    const genre = await Genre.create({ nama });
    return res.status(201).json({ id: genre.id, nama: genre.nama, jumlahManhwa: 0 });
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function update(req, res) {
  try {
    const nama = bacaNama(req.body);
    if (!nama) {
      return res.status(400).json({ message: 'Nama genre harus 2 sampai 100 karakter' });
    }

    const genre = await Genre.findByPk(req.params.id);
    if (!genre) {
      return res.status(404).json({ message: 'Genre tidak ditemukan' });
    }

    await genre.update({ nama });
    const jumlahManhwa = await Manhwa.count({ where: { genre_id: genre.id } });
    return res.json({ id: genre.id, nama: genre.nama, jumlahManhwa });
  } catch (err) {
    return tanganiError(res, err);
  }
}

async function remove(req, res) {
  try {
    const genre = await Genre.findByPk(req.params.id);
    if (!genre) {
      return res.status(404).json({ message: 'Genre tidak ditemukan' });
    }

    const dipakai = await Manhwa.count({ where: { genre_id: genre.id } });
    if (dipakai > 0) {
      return res.status(409).json({ message: `Genre masih dipakai ${dipakai} manhwa` });
    }

    await genre.destroy();
    return res.json({ message: 'Genre berhasil dihapus' });
  } catch (err) {
    return tanganiError(res, err);
  }
}

module.exports = { list, create, update, remove };