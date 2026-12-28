import { TestBed } from '@angular/core/testing';
import { CITIES, City } from '../../data/cities';
import { RouteMap } from './route-map';

describe('RouteMap', () => {
  const MADRID = findCity('Madrid');
  const MURCIA = findCity('Murcia');

  function findCity(name: string): City | undefined {
    return CITIES.find((city) => city.name === name);
  }

  async function show(origin?: City, destination?: City): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(RouteMap);
    fixture.componentRef.setInput('origin', origin ?? null);
    fixture.componentRef.setInput('destination', destination ?? null);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('draws the route between the two cities', async () => {
    const map = await show(MURCIA, MADRID);

    expect(map.querySelector('.route')).not.toBeNull();
  });

  it('marks the origin before the user chooses the destination', async () => {
    const map = await show(MURCIA);

    expect(map.querySelector('.origin')).not.toBeNull();
    expect(map.querySelector('.route')).toBeNull();
  });

  it('does not draw a route from a city to itself', async () => {
    const map = await show(MADRID, MADRID);

    expect(map.querySelector('.route')).toBeNull();
  });
});
