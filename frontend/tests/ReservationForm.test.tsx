import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import ReservationForm from '../src/components/ReservationForm'

function renderForm() {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <ReservationForm chargerId="abc" />
    </QueryClientProvider>,
  )
}

describe('ReservationForm', () => {
  it('asks for a date when none is chosen', async () => {
    renderForm()
    await userEvent.click(screen.getByRole('button', { name: /reserve/i }))
    expect(screen.getByRole('alert')).toHaveTextContent('Please choose a date.')
  })

  it('rejects a start time in the past', async () => {
    renderForm()
    await userEvent.type(screen.getByLabelText('Date'), '2020-01-01')
    await userEvent.click(screen.getByRole('button', { name: /reserve/i }))
    expect(screen.getByRole('alert')).toHaveTextContent('cannot start in the past')
  })
})