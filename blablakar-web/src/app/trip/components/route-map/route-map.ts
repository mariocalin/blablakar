import { Component, computed, input } from '@angular/core';
import { CITIES, City } from '../../data/cities';
import { IBERIA, Point } from './iberia';

const NORTH_WEST: Point = [-9.8, 44.1];
/** The units of the drawing for each degree of latitude. */
const SCALE = 40;
/** At the latitude of Madrid, a degree of longitude is shorter than one of latitude. */
const LONGITUDE_SCALE = SCALE * Math.cos((40 * Math.PI) / 180);
/** How much the route bends, as a part of its length. */
const BEND = 0.18;

interface Position {
  x: number;
  y: number;
}

/** The route of a trip on the map. It only decorates: the page says the cities with words too. */
@Component({
  selector: 'app-route-map',
  styleUrl: './route-map.css',
  templateUrl: './route-map.html',
})
export class RouteMap {
  readonly origin = input<City | null>(null);
  readonly destination = input<City | null>(null);

  protected readonly land = `M${IBERIA.map(toPosition).map(toText).join('L')}Z`;
  protected readonly cities = CITIES.map(toPoint).map(toPosition);
  protected readonly start = computed(() => findPosition(this.origin()));
  protected readonly end = computed(() => findPosition(this.destination()));
  protected readonly route = computed(() => toRoute(this.start(), this.end()));
}

function findPosition(city: City | null): Position | null {
  return city && toPosition(toPoint(city));
}

function toPoint({ longitude, latitude }: City): Point {
  return [longitude, latitude];
}

function toPosition([longitude, latitude]: Point): Position {
  return {
    x: round((longitude - NORTH_WEST[0]) * LONGITUDE_SCALE),
    y: round((NORTH_WEST[1] - latitude) * SCALE),
  };
}

/** A curve between the two cities, or nothing until there are two different ones. */
function toRoute(start: Position | null, end: Position | null): string {
  if (!start || !end || toText(start) === toText(end)) {
    return '';
  }
  const middle = {
    x: round((start.x + end.x) / 2 + (end.y - start.y) * BEND),
    y: round((start.y + end.y) / 2 - (end.x - start.x) * BEND),
  };
  return `M${toText(start)}Q${toText(middle)} ${toText(end)}`;
}

function toText({ x, y }: Position): string {
  return `${x},${y}`;
}

function round(value: number): number {
  return Math.round(value * 10) / 10;
}
