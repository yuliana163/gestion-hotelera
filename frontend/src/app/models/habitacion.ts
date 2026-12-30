import { Hotel } from './hotel';

export interface Habitacion {
  id: number;
  numero: number;
  tipo: string;
  capacidadMaxima: number;
  precioPorNoche: number;
  descripcion: string;
  estado: boolean;
  hotel: Hotel;
}