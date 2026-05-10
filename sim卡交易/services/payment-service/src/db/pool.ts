import { Pool } from 'pg';

const pool = new Pool({
  connectionString: process.env.DATABASE_URL || 'postgresql://simuser:simpwd123@localhost:5432/sim_trading',
  max: 10,
  idleTimeoutMillis: 30000,
});

export default pool;
