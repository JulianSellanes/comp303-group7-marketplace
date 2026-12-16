/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

// The server's message for one form field, in red under the field. Nothing when the field is fine.
function FieldError({ text }) {
  if (!text) {
    return null
  }
  return <span className="field-error">{text}</span>
}

export default FieldError
