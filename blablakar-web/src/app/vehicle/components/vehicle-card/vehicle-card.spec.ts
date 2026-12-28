import { TestBed } from '@angular/core/testing';
import { provideIcons } from '../../../shared/icons';
import { VehicleCard } from './vehicle-card';

describe('VehicleCard', () => {
  async function show(inputs: Record<string, unknown>): Promise<HTMLElement> {
    TestBed.configureTestingModule({ providers: [provideIcons()] });
    const fixture = TestBed.createComponent(VehicleCard);
    for (const [name, value] of Object.entries(inputs)) {
      fixture.componentRef.setInput(name, value);
    }
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the license plate in upper case while the user writes it', async () => {
    const card = await show({ licensePlate: 'es12' });

    expect(card.querySelector('text')?.textContent).toBe('ES12');
  });

  it.each([
    [null, 0],
    [-1, 0],
    [2.5, 2],
    [4, 4],
    [50, 8],
  ])('with %s seats, draws %i passengers', async (seats, passengers) => {
    const card = await show({ seats });

    expect(card.querySelectorAll('mat-icon')).toHaveLength(passengers);
  });
});
