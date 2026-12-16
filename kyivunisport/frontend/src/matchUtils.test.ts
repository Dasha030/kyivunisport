import { describe, expect, it } from 'vitest';
import { setsScore } from './matchUtils';

describe('setsScore', () => {
  it('рахує виграні партії кожної команди', () => {
    const sets = [
      { setNo: 1, homePoints: 25, awayPoints: 20 },
      { setNo: 2, homePoints: 20, awayPoints: 25 },
      { setNo: 3, homePoints: 25, awayPoints: 22 },
      { setNo: 4, homePoints: 25, awayPoints: 10 },
    ];
    expect(setsScore({ sets })).toEqual({ home: 3, away: 1 });
  });

  it('для матчу без партій рахунок 0:0', () => {
    expect(setsScore({ sets: [] })).toEqual({ home: 0, away: 0 });
  });
});
