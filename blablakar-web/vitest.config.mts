import { defineConfig } from 'vitest/config';

export default defineConfig({
  test: {
    // The first test of each file also prepares Angular and Material. On a busy computer it needs more than 5 seconds
    testTimeout: 20_000,
  },
});
