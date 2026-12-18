// =============================================================================
// DEVELOPER 1 - INDUSTRY TERMINOLOGY PRESETS (localStorage)
// Lets each organization show custom labels (Student/Desk, Customer/Teller, etc.)
// without changing the frozen MySQL 'tenants' table.
// =============================================================================

export const INDUSTRY_PRESETS = {
  COLLEGE: {
    visitor: "Student",
    station: "Desk",
    location: "Campus",
    defaultBranch: "Main Campus",
  },
  BANK: {
    visitor: "Customer",
    station: "Teller",
    location: "Branch",
    defaultBranch: "Main Branch",
  },
  VISA: {
    visitor: "Applicant",
    station: "Booth",
    location: "Center",
    defaultBranch: "Application Center",
  },
  CLINIC: {
    visitor: "Patient",
    station: "Room",
    location: "Wing",
    defaultBranch: "Main OPD Wing",
  },
  GENERAL: {
    visitor: "Visitor",
    station: "Counter",
    location: "Branch",
    defaultBranch: "Main Branch",
  },
};

const DEFAULT_LABELS = {
  industry: "GENERAL",
  visitor: "Visitor",
  station: "Counter",
  location: "Branch",
};

export function saveOrgLabels(orgCode, labels) {
  if (!orgCode) return;
  const key = "qw_labels_" + orgCode.toUpperCase();
  localStorage.setItem(key, JSON.stringify({ ...DEFAULT_LABELS, ...labels }));
}

export function getOrgLabels(orgCode) {
  if (!orgCode) return DEFAULT_LABELS;
  const key = "qw_labels_" + orgCode.toUpperCase();
  const raw = localStorage.getItem(key);
  if (!raw) return DEFAULT_LABELS;
  try {
    return { ...DEFAULT_LABELS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_LABELS;
  }
}
