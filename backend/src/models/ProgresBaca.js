const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const ProgresBaca = sequelize.define('ProgresBaca', {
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
  chapter_terakhir: {
    type: DataTypes.INTEGER.UNSIGNED,
    allowNull: false,
    defaultValue: 0,
  },
  status: {
    type: DataTypes.ENUM('Reading', 'Completed', 'On Hold', 'Dropped'),
    allowNull: false,
    defaultValue: 'Reading',
  },
}, {
  tableName: 'progres_baca',
});

module.exports = ProgresBaca;