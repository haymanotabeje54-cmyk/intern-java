interface StatusBadgeProps {
  status: string;
}

export function StatusBadge({ status }: StatusBadgeProps) {
  const normalized = (status || '').toUpperCase();
  let variant = 'badge';

  if (
    ['APPROVED', 'PRESENT', 'READ', 'PAID', 'COMPLETED', 'ACTIVE'].includes(
      normalized
    )
  ) {
    variant = 'badge badge-success';
  } else if (
    ['PENDING', 'SUBMITTED', 'LATE', 'UNREAD', 'REVISION_REQUIRED'].includes(
      normalized
    )
  ) {
    variant = 'badge badge-warning';
  } else if (['REJECTED', 'ABSENT', 'FAILED'].includes(normalized)) {
    variant = 'badge badge-danger';
  } else if (['EXCUSED'].includes(normalized)) {
    variant = 'badge badge-accent';
  }

  return <span className={variant}>{normalized.replace('_', ' ')}</span>;
}

