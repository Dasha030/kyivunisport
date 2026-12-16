import { api } from './client';
import type { Venue } from '../types';

export async function fetchVenues(): Promise<Venue[]> {
  const { data } = await api.get<Venue[]>('/public/venues');
  return data;
}
