export interface CustomerAddress {
  id: number;
  fullName: string;
  phone: string;
  addressLineOne: string;
  addressLineTwo?: string;
  city: string;
  state: string;
  pincode: string;
  default: boolean;
}

export interface AddressRequest {
  fullName: string;
  phone: string;
  addressLineOne: string;
  addressLineTwo?: string;
  city: string;
  state: string;
  pincode: string;
  isDefault: boolean;
}
