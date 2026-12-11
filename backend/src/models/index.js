const User = require('./User');
const Genre = require('./Genre');
const Manhwa = require('./Manhwa');
const ProgresBaca = require('./ProgresBaca');

Genre.hasMany(Manhwa, { foreignKey: 'genre_id', as: 'manhwa' });
Manhwa.belongsTo(Genre, { foreignKey: 'genre_id', as: 'genre' });

User.hasMany(ProgresBaca, { foreignKey: 'user_id', as: 'progres' });
ProgresBaca.belongsTo(User, { foreignKey: 'user_id', as: 'user' });

Manhwa.hasMany(ProgresBaca, { foreignKey: 'manhwa_id', as: 'progres' });
ProgresBaca.belongsTo(Manhwa, { foreignKey: 'manhwa_id', as: 'manhwa' });

module.exports = { User, Genre, Manhwa, ProgresBaca };