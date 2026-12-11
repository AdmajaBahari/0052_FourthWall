const express = require('express');
const cors = require('cors');
const authRoutes = require('./routes/authRoutes');
const genreRoutes = require('./routes/genreRoutes');
const manhwaRoutes = require('./routes/manhwaRoutes');
const progresRoutes = require('./routes/progresRoutes');
const catatanRoutes = require('./routes/catatanRoutes');
const koleksiRoutes = require('./routes/koleksiRoutes');

const app = express();

app.use(cors());
app.use(express.json());

app.get('/', (req, res) => {
  res.json({
    app: 'FourthWall API',
    status: 'berjalan',
    cek: '/api/health',
  });
});

app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', app: 'FourthWall API' });
});

app.use('/api/auth', authRoutes);
app.use('/api/genres', genreRoutes);
app.use('/api/manhwa', manhwaRoutes);
app.use('/api/progres', progresRoutes);
app.use('/api/catatan', catatanRoutes);
app.use('/api/koleksi', koleksiRoutes);

module.exports = app;