import {
  Bike, Camera, Gamepad2, Home, Package, Tent, Wrench, type LucideIcon
} from 'lucide-react'

const ICONS: Record<string, LucideIcon> = {
  camera: Camera,
  bike: Bike,
  wrench: Wrench,
  home: Home,
  tent: Tent,
  'gamepad-2': Gamepad2,
  package: Package
}

export function CategoryIcon({ name, className }: { name?: string | null; className?: string }) {
  const Icon = (name && ICONS[name]) || Package
  return <Icon className={className} />
}
