import { describe, expect, it } from 'vitest'
import { transitionAlertStatus } from '../risk'

describe('transitionAlertStatus', () => {
  it('moves from PENDING to RESOLVED when processing', () => {
    expect(transitionAlertStatus('PENDING', 'process')).toBe('RESOLVED')
  })

  it('moves to CLOSED when closing', () => {
    expect(transitionAlertStatus('RESOLVED', 'close')).toBe('CLOSED')
  })

  it('keeps CLOSED status', () => {
    expect(transitionAlertStatus('CLOSED', 'process')).toBe('CLOSED')
  })
})
