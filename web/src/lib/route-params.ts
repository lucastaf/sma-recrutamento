/** Path ids are positive integers; anything else is treated as "not found". */
export function parseId(value: string): number | null {
  const id = Number(value);
  return Number.isInteger(id) && id > 0 ? id : null;
}
