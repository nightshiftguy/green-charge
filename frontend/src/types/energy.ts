export type FuelPercent = { fuel: string; perc: number };

export type DayMix = {
  date: string; // "2026-12-09"
  averages: FuelPercent[];
  cleanEnergyPercent: number;
};

export type BestWindow = {
  window: {
    from: string; // ISO with offset, e.g. "2026-12-09T00:30:00+01:00"
    to: string;
    generationmix: FuelPercent[];
  };
  cleanEnergyPercent: number;
};