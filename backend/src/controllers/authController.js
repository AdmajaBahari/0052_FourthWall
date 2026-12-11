const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const User = require('../models/User');

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function teks(value) {
  return typeof value === 'string' ? value.trim() : '';
}

function buatAccessToken(user) {
  return jwt.sign(
    { id: user.id, role: user.role },
    process.env.JWT_ACCESS_SECRET,
    { expiresIn: process.env.JWT_ACCESS_EXPIRES || '15m' }
  );
}

function buatRefreshToken(user) {
  return jwt.sign(
    { id: user.id },
    process.env.JWT_REFRESH_SECRET,
    { expiresIn: process.env.JWT_REFRESH_EXPIRES || '7d' }
  );
}

async function register(req, res) {
  try {
    const nama = teks(req.body.nama);
    const email = teks(req.body.email);
    const password = typeof req.body.password === 'string' ? req.body.password : '';

    if (!nama || !email || !password) {
      return res.status(400).json({ message: 'Nama, email, dan password wajib diisi' });
    }
    if (nama.length < 3 || nama.length > 100) {
      return res.status(400).json({ message: 'Nama harus 3 sampai 100 karakter' });
    }
    if (!EMAIL_REGEX.test(email)) {
      return res.status(400).json({ message: 'Format email tidak valid' });
    }
    if (password.length < 8) {
      return res.status(400).json({ message: 'Password minimal 8 karakter' });
    }

    const sudahAda = await User.findOne({ where: { email } });
    if (sudahAda) {
      return res.status(409).json({ message: 'Email sudah terdaftar' });
    }

    const password_hash = await bcrypt.hash(password, 10);
    const user = await User.create({ nama, email, password_hash });

    return res.status(201).json({
      id: user.id,
      nama: user.nama,
      email: user.email,
      role: user.role,
    });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server' });
  }
}

async function login(req, res) {
  try {
    const email = teks(req.body.email);
    const password = typeof req.body.password === 'string' ? req.body.password : '';

    if (!email || !password) {
      return res.status(400).json({ message: 'Email dan password wajib diisi' });
    }

    const user = await User.findOne({ where: { email } });
    if (!user) {
      return res.status(401).json({ message: 'Email atau password salah' });
    }

    const cocok = await bcrypt.compare(password, user.password_hash);
    if (!cocok) {
      return res.status(401).json({ message: 'Email atau password salah' });
    }

    return res.json({
      accessToken: buatAccessToken(user),
      refreshToken: buatRefreshToken(user),
      user: {
        id: user.id,
        nama: user.nama,
        email: user.email,
        role: user.role,
      },
    });
  } catch (err) {
  console.error(err);
  return res.status(500).json({ message: 'Terjadi kesalahan server' });
}
}

async function refresh(req, res) {
  try {
    const { refreshToken } = req.body;

    if (!refreshToken) {
      return res.status(400).json({ message: 'Refresh token wajib diisi' });
    }

    let decoded;
    try {
      decoded = jwt.verify(refreshToken, process.env.JWT_REFRESH_SECRET);
    } catch (err) {
      return res.status(401).json({ message: 'Refresh token tidak valid atau kedaluwarsa' });
    }

    const user = await User.findByPk(decoded.id);
    if (!user) {
      return res.status(401).json({ message: 'User tidak ditemukan' });
    }

    return res.json({
      accessToken: buatAccessToken(user),
    });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server' });
  }
}

async function profile(req, res) {
  try {
    const user = await User.findByPk(req.user.id);
    if (!user) {
      return res.status(404).json({ message: 'User tidak ditemukan' });
    }

    return res.json({
      id: user.id,
      nama: user.nama,
      email: user.email,
      role: user.role,
    });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server' });
  }
}

// PUT /api/auth/profile  { nama } (REQ-SET-1, REQ-SET-4)
async function updateProfile(req, res) {
  try {
    const nama = teks(req.body?.nama);
    if (nama.length < 3 || nama.length > 100) {
      return res.status(400).json({ message: 'Nama pengguna harus 3 sampai 100 karakter' });
    }

    const user = await User.findByPk(req.user.id);
    if (!user) {
      return res.status(404).json({ message: 'User tidak ditemukan' });
    }

    await user.update({ nama });
    return res.json({
      id: user.id,
      nama: user.nama,
      email: user.email,
      role: user.role,
    });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server' });
  }
}

// PUT /api/auth/password  { passwordLama, passwordBaru, konfirmasiPassword } (REQ-SET-2..4)
async function updatePassword(req, res) {
  try {
    const passwordLama = typeof req.body?.passwordLama === 'string' ? req.body.passwordLama : '';
    const passwordBaru = typeof req.body?.passwordBaru === 'string' ? req.body.passwordBaru : '';
    const konfirmasiPassword =
      typeof req.body?.konfirmasiPassword === 'string' ? req.body.konfirmasiPassword : '';

    if (!passwordLama || !passwordBaru || !konfirmasiPassword) {
      return res.status(400).json({ message: 'Semua kolom password wajib diisi' });
    }
    if (passwordBaru.length < 8) {
      return res.status(400).json({ message: 'Password baru minimal 8 karakter' });
    }
    if (passwordBaru !== konfirmasiPassword) {
      return res.status(400).json({ message: 'Konfirmasi password baru tidak sama' });
    }

    const user = await User.findByPk(req.user.id);
    if (!user) {
      return res.status(404).json({ message: 'User tidak ditemukan' });
    }

    const cocok = await bcrypt.compare(passwordLama, user.password_hash);
    if (!cocok) {
      return res.status(400).json({ message: 'Password lama salah' });
    }

    const password_hash = await bcrypt.hash(passwordBaru, 10);
    await user.update({ password_hash });

    return res.json({ message: 'Password berhasil diperbarui' });
  } catch (err) {
    return res.status(500).json({ message: 'Terjadi kesalahan server' });
  }
}

module.exports = { register, login, refresh, profile, updateProfile, updatePassword };