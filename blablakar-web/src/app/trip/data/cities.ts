export interface City {
  name: string;
  latitude: number;
  longitude: number;
}

/** The places that the user can choose. The API only knows coordinates, and nobody writes them by hand. */
export const CITIES: readonly City[] = [
  { name: 'A Coruña', latitude: 43.3623, longitude: -8.4115 },
  { name: 'Albacete', latitude: 38.9943, longitude: -1.8585 },
  { name: 'Alicante', latitude: 38.3452, longitude: -0.481 },
  { name: 'Almería', latitude: 36.834, longitude: -2.4637 },
  { name: 'Badajoz', latitude: 38.8794, longitude: -6.9707 },
  { name: 'Barcelona', latitude: 41.3874, longitude: 2.1686 },
  { name: 'Bilbao', latitude: 43.263, longitude: -2.935 },
  { name: 'Burgos', latitude: 42.3439, longitude: -3.6969 },
  { name: 'Cádiz', latitude: 36.5271, longitude: -6.2886 },
  { name: 'Cartagena', latitude: 37.6257, longitude: -0.9966 },
  { name: 'Castellón de la Plana', latitude: 39.9864, longitude: -0.0513 },
  { name: 'Córdoba', latitude: 37.8882, longitude: -4.7794 },
  { name: 'Gijón', latitude: 43.5322, longitude: -5.6611 },
  { name: 'Girona', latitude: 41.9794, longitude: 2.8214 },
  { name: 'Granada', latitude: 37.1773, longitude: -3.5986 },
  { name: 'Huelva', latitude: 37.2614, longitude: -6.9447 },
  { name: 'Jaén', latitude: 37.7796, longitude: -3.7849 },
  { name: 'León', latitude: 42.5987, longitude: -5.5671 },
  { name: 'Lleida', latitude: 41.6176, longitude: 0.62 },
  { name: 'Logroño', latitude: 42.4627, longitude: -2.445 },
  { name: 'Madrid', latitude: 40.4168, longitude: -3.7038 },
  { name: 'Málaga', latitude: 36.7213, longitude: -4.4214 },
  { name: 'Murcia', latitude: 37.9922, longitude: -1.1307 },
  { name: 'Oviedo', latitude: 43.3619, longitude: -5.8494 },
  { name: 'Pamplona', latitude: 42.8125, longitude: -1.6458 },
  { name: 'Salamanca', latitude: 40.9701, longitude: -5.6635 },
  { name: 'San Sebastián', latitude: 43.3183, longitude: -1.9812 },
  { name: 'Santander', latitude: 43.4623, longitude: -3.81 },
  { name: 'Sevilla', latitude: 37.3891, longitude: -5.9845 },
  { name: 'Tarragona', latitude: 41.1189, longitude: 1.2445 },
  { name: 'Toledo', latitude: 39.8628, longitude: -4.0273 },
  { name: 'Valencia', latitude: 39.4699, longitude: -0.3763 },
  { name: 'Valladolid', latitude: 41.6523, longitude: -4.7245 },
  { name: 'Vigo', latitude: 42.2406, longitude: -8.7207 },
  { name: 'Zaragoza', latitude: 41.6488, longitude: -0.8891 },
];
