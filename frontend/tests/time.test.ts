import { describe, expect, it } from 'vitest'
import { dayKey, warsawToIso } from '../src/utils/time'

describe('warsawToIso', () => {
  it('converts winter Warsaw time (UTC+1) to UTC', () => {
    expect(warsawToIso('2026-12-10', 10)).toBe('2026-12-10T09:00:00.000Z')
  })

  it('converts summer Warsaw time (UTC+2) to UTC', () => {
    expect(warsawToIso('2026-07-10', 10)).toBe('2026-07-10T08:00:00.000Z')
  })

  it('handles midnight crossing into the previous UTC day', () => {
    expect(warsawToIso('2026-12-10', 0)).toBe('2026-12-09T23:00:00.000Z')
  })
})

describe('dayKey', () => {
  it('uses the Warsaw day, not the UTC day', () => {
    // 23:30 UTC is already the next day in Warsaw
    expect(dayKey('2026-12-09T23:30:00Z')).toBe('2026-12-10')
  })
})