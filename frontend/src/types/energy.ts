export type FuelPercent = { fuel: string; perc: number };

export type DayMix = {
  date: string; // "2026-12-09"
  averages: FuelPercent[];
  cleanEnergyPercent: number;
};