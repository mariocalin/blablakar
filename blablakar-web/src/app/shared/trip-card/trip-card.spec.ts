import { TestBed } from '@angular/core/testing';
import { TripCard } from './trip-card';

describe('TripCard', () => {
  async function show(inputs: Record<string, unknown>): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(TripCard);
    for (const [name, value] of Object.entries(inputs)) {
      fixture.componentRef.setInput(name, value);
    }
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the route and the date', async () => {
    const card = await show({ origin: 'Murcia', destination: 'Madrid', date: '2090-01-01T10:00' });

    expect(card.querySelector('.route')?.textContent).toContain('Murcia');
    expect(card.querySelector('.route')?.textContent).toContain('Madrid');
    expect(card.querySelector('.details')?.textContent).toContain('1 Jan 2090, 10:00');
  });

  it('says what is missing while the user writes the trip', async () => {
    const card = await show({});

    expect(card.querySelectorAll('.route .empty')).toHaveLength(2);
    expect(card.querySelector('.details')?.textContent?.trim()).toBe('Date and time');
  });

  it.each([
    [1, '1 seat'],
    [3, '3 seats'],
  ])('with %i free, says "%s"', async (seats, text) => {
    const card = await show({ seats });

    expect(card.querySelector('.details span:last-child')?.textContent).toBe(text);
  });
});
