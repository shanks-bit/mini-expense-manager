export type Expense = {
  id: number; date: string; amount: number; vendor: string; category: string;
  description: string | null; anomaly: boolean; categoryAverage: number | null
}
export type Dashboard = {
  month: string; monthlyCategoryTotals: Record<string, number>;
  topVendors: { vendor: string; total: number }[];
  anomalyCount: number; anomalies: Expense[]
}
