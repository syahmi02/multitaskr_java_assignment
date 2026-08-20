const DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday',
        'Saturday', 'Sunday'];
const CSRF_PARAM = '_csrf';

$(document).ready(function(){
    const csrfToken = $('#week').data('csrf');

    function buildDay(day)
    {
        let card = $('<div class="day"></div>').attr('data-day', day);
        card.append($('<h3></h3>').text(day));
        let row = $('<div class="day-row"></div>');
        row.append($('<input type="text">').attr('placeholder', 'Add a plan'));
        row.append($('<button class="add">Add</button>'));
        card.append(row);
        card.append($('<ul></ul>'));
        return card;
    }

    // Build the empty week once; loadPlans() fills each day's <ul>
    DAYS.forEach(function(day){
        $('#week').append(buildDay(day));
    });

    // jquery-3.7.1.slim.min.js is the build used on this page, and slim drops
    // the ajax module entirely - $.get/$.post do not exist on it. That used to
    // throw as soon as the page loaded, before the click handlers below ever
    // got registered, which is why nothing on the page appeared to work.
    function loadPlans()
    {
        fetch('Plans', {credentials: 'same-origin'})
            .then(function(res){
                if (res.status === 401) {
                    // The session expired while the page was open
                    window.location = 'main.jsp';
                    return '';
                }
                return res.text();
            })
            .then(function(html){
                $('.day ul').empty();
                $(html).each(function(){
                    let day = $(this).attr('data-day');
                    $('.day[data-day="' + day + '"] ul').append(this);
                });
            });
    }

    function post(params)
    {
        params[CSRF_PARAM] = csrfToken;
        fetch('Plans', {
            method: 'POST',
            credentials: 'same-origin',
            body: new URLSearchParams(params)
        }).then(loadPlans);
    }

    loadPlans();

    $('#week').on('click', '.add', function(){
        let card = $(this).closest('.day');
        let input = card.find('input');
        let text = input.val().trim();

        if(text === '')
        {
            alert("You need to add something to your plan!");
        }
        else
        {
            post({action: 'add', day: card.attr('data-day'), text: text});
        }

        input.val('');
    });

    $('#week').on('keypress', 'input', function(e){
        if(e.which === 13)
        {
            $(this).closest('.day').find('.add').click();
        }
    });

    $('#week').on('click', 'li', function(e){
        let id = $(this).attr('data-id');

        if($(e.target).prop('tagName') === 'SPAN')
        {
            post({action: 'delete', id: id});
        }
        else
        {
            post({action: 'toggle', id: id});
        }
    });
});
