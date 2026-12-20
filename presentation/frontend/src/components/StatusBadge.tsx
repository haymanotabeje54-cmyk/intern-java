interface StatusBadgeProps {
  status: string;
}

export function StatusBadge({ status }: StatusBadgeProps) {
  const normalized = (status || '').toUpperCase();
  let tone = 'is-neutral';

  if (
    ['APPROVED', 'PRESENT', 'READ', 'PAID', 'COMPLETED', 'ACTIVE', 'VERIFIED', 'GOOD_STANDING'].includes(
      normalized,
    )
  ) {
    tone = 'is-success';
  } else if (
    ['PENDING', 'PENDING_PLACEMENT', 'SUBMITTED', 'LATE', 'UNREAD', 'REVISION_REQUIRED', 'AT_RISK'].includes(
      normalized,
    )
  ) {
    tone = 'is-warning';
  } else if (['REJECTED', 'ABSENT', 'FAILED', 'FAILED_ABSENCE', 'FAILED_ABSENCE_RULE', 'TERMINATED'].includes(normalized)) {
    tone = 'is-danger';
  } else if (['EXCUSED'].includes(normalized)) {
    tone = 'is-accent';
  }

  const label = normalized
    .replace('FAILED_ABSENCE_RULE', 'Failed (5 Abs)')
    .replace('FAILED_ABSENCE', 'Failed (5 Abs)')
    .replace('PENDING_PLACEMENT', 'Unplaced')
    .replace('GOOD_STANDING', 'Good Standing')
    .toLowerCase()
    .split('_')
    .map((word) => (word ? word[0].toUpperCase() + word.slice(1) : ''))
    .join(' ');

  return <span className={`status-label ${tone}`}>{label}</span>;
}
