const User = require('./User');
const Genre = require('./Genre');
const Manhwa = require('./Manhwa');

Genre.hasMany(Manhwa, { foreignKey: 'genre_id', as: 'manhwa' });
Manhwa.belongsTo(Genre, { foreignKey: 'genre_id', as: 'genre' });

module.exports = { User, Genre, Manhwa };