def total(boxes, labels, cards):
    """Calculate the total packing charge in cents."""
    for count in (boxes, labels, cards):
        if isinstance(count, bool) or not isinstance(count, int) or count < 0:
            raise ValueError("invalid quantity")
    return boxes * 300 + labels * 20 + cards * 50
