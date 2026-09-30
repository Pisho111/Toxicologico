import type { Company } from '../types/company'

export const COMPANY_IDS = {
  aperamSouthAmerica: 'aperam-south-america',
  aperamBioenergia: 'aperam-bioenergia',
  souzaLima: 'souza-lima',
  vanservice: 'vanservice',
  convaco: 'convaco',
} as const

export const COMPANIES: Company[] = [
  {
    id: COMPANY_IDS.aperamSouthAmerica,
    name: 'Aperam South America',
    areas: ['GGS', 'GGSB', 'GSP', 'GSPA', 'GGSC'],
    active: true,
  },
  {
    id: COMPANY_IDS.aperamBioenergia,
    name: 'Aperam Bioenergia',
    areas: [],
    active: true,
  },
  {
    id: COMPANY_IDS.souzaLima,
    name: 'Souza Lima',
    areas: ['GSP', 'GSPA'],
    active: true,
  },
  {
    id: COMPANY_IDS.vanservice,
    name: 'Vanservice',
    areas: [],
    active: true,
  },
  {
    id: COMPANY_IDS.convaco,
    name: 'Convaço',
    areas: [],
    active: true,
  },
]