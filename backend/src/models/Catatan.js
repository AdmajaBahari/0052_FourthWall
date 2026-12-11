const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Catatan = sequelize.define('Catatan', {
  id: {
    type: DataTypes.INTEGER.UNSIGNED,
    autoIncrement: true,
    primaryKey: true,
  },
  user_id: {
    type: DataTypes.INTEGER.UNSIGNED,
    allowNull: false,
  },
  manhwa_id: {
    type: DataTypes.INTEGER.UNSIGNED,
    allowNull: false,
  },
  judul: {
    type: DataTypes.STRING(200),
    allowNull: false,
  },
  isi: {
    type: DataTypes.TEXT,
    allowNull: false,
  },
}, {
  tableName: 'catatan',
});

module.exports = Catatan;