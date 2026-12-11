const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const KoleksiManhwa = sequelize.define('KoleksiManhwa', {
  koleksi_id: {
    type: DataTypes.INTEGER.UNSIGNED,
    allowNull: false,
    primaryKey: true,
  },
  manhwa_id: {
    type: DataTypes.INTEGER.UNSIGNED,
    allowNull: false,
    primaryKey: true,
  },
}, {
  tableName: 'koleksi_manhwa',
});

module.exports = KoleksiManhwa;
