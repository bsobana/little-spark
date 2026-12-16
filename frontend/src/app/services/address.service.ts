import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AddressRequest, CustomerAddress } from '../models/address.model';

@Injectable({ providedIn: 'root' })
export class AddressService {
  private readonly apiUrl = `${environment.apiUrl}/me/addresses`;

  constructor(private http: HttpClient) {}

  getAddresses(): Observable<CustomerAddress[]> {
    return this.http.get<CustomerAddress[]>(this.apiUrl);
  }

  createAddress(request: AddressRequest): Observable<CustomerAddress> {
    return this.http.post<CustomerAddress>(this.apiUrl, request);
  }

  updateAddress(addressId: number, request: AddressRequest): Observable<CustomerAddress> {
    return this.http.put<CustomerAddress>(`${this.apiUrl}/${addressId}`, request);
  }

  deleteAddress(addressId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${addressId}`);
  }
}
