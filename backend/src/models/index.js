const User = require('./User');
const Genre = require('./Genre');
const Manhwa = require('./Manhwa');
const ProgresBaca = require('./ProgresBaca');
const Catatan = require('./Catatan');
const Koleksi = require('./Koleksi');
const KoleksiManhwa = require('./KoleksiManhwa');

Genre.hasMany(Manhwa, { foreignKey: 'genre_id', as: 'manhwa' });
Manhwa.belongsTo(Genre, { foreignKey: 'genre_id', as: 'genre' });

User.hasMany(ProgresBaca, { foreignKey: 'user_id', as: 'progres' });
ProgresBaca.belongsTo(User, { foreignKey: 'user_id', as: 'user' });

Manhwa.hasMany(ProgresBaca, { foreignKey: 'manhwa_id', as: 'progres' });
ProgresBaca.belongsTo(Manhwa, { foreignKey: 'manhwa_id', as: 'manhwa' });

User.hasMany(Catatan, { foreignKey: 'user_id', as: 'catatan' });
Catatan.belongsTo(User, { foreignKey: 'user_id', as: 'user' });

Manhwa.hasMany(Catatan, { foreignKey: 'manhwa_id', as: 'catatan' });
Catatan.belongsTo(Manhwa, { foreignKey: 'manhwa_id', as: 'manhwa' });

User.hasMany(Koleksi, { foreignKey: 'user_id', as: 'koleksi' });
Koleksi.belongsTo(User, { foreignKey: 'user_id', as: 'user' });

Koleksi.belongsToMany(Manhwa, {
  through: KoleksiManhwa,
  foreignKey: 'koleksi_id',
  otherKey: 'manhwa_id',
  as: 'manhwa',
});
Manhwa.belongsToMany(Koleksi, {
  through: KoleksiManhwa,
  foreignKey: 'manhwa_id',
  otherKey: 'koleksi_id',
  as: 'koleksi',
});

module.exports = { User, Genre, Manhwa, ProgresBaca, Catatan, Koleksi, KoleksiManhwa };