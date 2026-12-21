import { Button, Space } from 'antd'
import DatePicker, { DateObject } from 'react-multi-date-picker'
import gregorian from 'react-date-object/calendars/gregorian'
import persian from 'react-date-object/calendars/persian'
import gregorianEn from 'react-date-object/locales/gregorian_en'
import persianFa from 'react-date-object/locales/persian_fa'

const apiFormat = 'YYYY-MM-DD'

type ShamsiDatePickerProps = {
  /** Gregorian date-only value in YYYY-MM-DD format. */
  value?: string | null
  onChange?: (value: string | null) => void
  id?: string
  disabled?: boolean
}

export function ShamsiDatePicker({ value, onChange, id, disabled }: ShamsiDatePickerProps) {
  const gregorianDate = value
    ? new DateObject({ date: value, format: apiFormat, calendar: gregorian, locale: gregorianEn })
    : null
  const selected = gregorianDate?.isValid && gregorianDate.format(apiFormat) === value
    ? gregorianDate.convert(persian, persianFa)
    : null

  return (
    <Space dir="rtl">
      <DatePicker
        value={selected}
        calendar={persian}
        locale={persianFa}
        format="YYYY/MM/DD"
        editable={false}
        disabled={disabled}
        onChange={(date) => {
          onChange?.(date ? new DateObject(date).convert(gregorian, gregorianEn).format(apiFormat) : null)
        }}
        render={(displayValue, openCalendar) => (
          <Button id={id} disabled={disabled} onClick={openCalendar}>
            {displayValue || '\u0627\u0646\u062a\u062e\u0627\u0628 \u062a\u0627\u0631\u06cc\u062e'}
          </Button>
        )}
      />
      {selected && onChange && (
        <Button disabled={disabled} onClick={() => onChange(null)}>
          {'\u067e\u0627\u06a9 \u06a9\u0631\u062f\u0646'}
        </Button>
      )}
    </Space>
  )
}
