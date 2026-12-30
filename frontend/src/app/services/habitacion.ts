import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Habitacion as HabitacionModelo } from '../models/habitacion';

@Service()
export class Habitacion {

    private http = inject(HttpClient)

    private readonly url = 'http://localhost:8080/habitaciones';

    getHabitaciones(): Observable<HabitacionModelo[]> {
        return this.http.get<HabitacionModelo[]>(this.url);
    }
    
}
