import { Download } from 'lucide-react';

export type ActiveNavSection = 'workspace' | 'rescue_lab' | 'prompt_schema' | 'pixel_parity';

interface TopNavProps {
  activeSection: ActiveNavSection;
  onSelectSection: (section: ActiveNavSection) => void;
  onExportLibrary: () => void;
}

const NAV_ITEMS: Array<{ id: ActiveNavSection; label: string }> = [
  { id: 'workspace', label: 'Workspace' },
  { id: 'rescue_lab', label: 'JSON Rescue Lab' },
  { id: 'prompt_schema', label: 'Prompt & Schema' },
  { id: 'pixel_parity', label: 'Pixel 11 Parity' },
];

export function TopNav({
  activeSection,
  onSelectSection,
  onExportLibrary,
}: TopNavProps) {
  return (
    <header className="sticky top-0 z-30 h-14 flex items-center justify-between gap-8 px-4 sm:px-6 bg-white/95 dark:bg-slate-950/95 backdrop-blur border-b border-slate-200 dark:border-slate-800">
      <a
        href="#workspace"
        onClick={(e) => {
          e.preventDefault();
          onSelectSection('workspace');
        }}
        className="text-base sm:text-lg font-bold tracking-tight text-slate-900 dark:text-slate-100 whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-500 rounded"
      >
        Devinehelp
      </a>

      <nav
        aria-label="Primary navigation"
        className="hidden md:flex items-center gap-6 text-sm font-medium"
      >
        {NAV_ITEMS.map((item) => {
          const isActive = activeSection === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onSelectSection(item.id)}
              aria-current={isActive ? 'page' : undefined}
              className={`py-1 whitespace-nowrap shrink-0 transition-colors border-b-2 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-500 ${
                isActive
                  ? 'border-sky-600 dark:border-sky-400 text-slate-900 dark:text-white font-semibold'
                  : 'border-transparent text-slate-600 dark:text-slate-400 hover:text-slate-900 dark:hover:text-slate-200 hover:border-slate-300 dark:hover:border-slate-700'
              }`}
            >
              {item.label}
            </button>
          );
        })}
      </nav>

      <div className="flex items-center shrink-0">
        <button
          type="button"
          onClick={onExportLibrary}
          className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-semibold text-white bg-sky-600 hover:bg-sky-500 dark:bg-sky-500 dark:hover:bg-sky-400 dark:text-slate-950 rounded-lg transition-colors whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-sky-500"
        >
          <Download className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
          <span>Export Library JSON</span>
        </button>
      </div>
    </header>
  );
}
