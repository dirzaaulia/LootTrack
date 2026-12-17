export function cleanTitle(title: string): string {
    return title
        .replace(/[™®©]/g, '')
        .toLowerCase()
        .replace(/[^a-z0-9]/g, ' ')
        .replace(/\s+/g, ' ')
        .trim();
}

export function baseCleanTitle(title: string): string {
    return cleanTitle(title)
        .replace(
            /\b(standard edition|pc edition|steam edition|digital edition|complete edition|definitive edition|game of the year edition|goty edition|goty|nintendo switch edition|ps5 edition|ps4 edition|pc|steam|windows|ps5|ps4|xbox one|xbox series x s|xbox series x|xbox|nintendo switch|switch|standard|edition)\b/g,
            '',
        )
        .replace(/\s+/g, ' ')
        .trim();
}
