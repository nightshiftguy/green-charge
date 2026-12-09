export type Charger = { publicId: string; code: string; name: string; location: string };

export type Reservation = { publicId: string; startDate: string; endDate: string };

export type ChargerDetails = Charger & {
  reservedDates: { myReservations: Reservation[]; allReservations: Reservation[] };
};

export type UserReservation = Reservation & {
  chargerPublicId: string;
  chargerCode: string;
  chargerName: string;
};

export type UserReservations = { reservations: UserReservation[] };